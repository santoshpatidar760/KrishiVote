import React, { useState } from 'react';
import { 
  Container, 
  Row, 
  Col, 
  Card, 
  Form, 
  Button, 
  InputGroup,
  Badge,
  Dropdown,
  Tab,
  Tabs,
  Modal
} from 'react-bootstrap';

const CropsPage = () => {
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');
  const [selectedSeason, setSelectedSeason] = useState('All');
  const [showModal, setShowModal] = useState(false);

  // Mock crop data
  const crops = [
    {
      id: 1,
      name: "Wheat",
      category: "Cereal",
      season: "Rabi",
      soilType: "Loamy",
      waterRequirement: "Medium",
      duration: "120 days",
      yield: "25-30 quintals/hectare",
      image: "/api/placeholder/300/200"
    },
    {
      id: 2,
      name: "Rice",
      category: "Cereal",
      season: "Kharif",
      soilType: "Clay",
      waterRequirement: "High",
      duration: "100-120 days",
      yield: "35-40 quintals/hectare",
      image: "/api/placeholder/300/200"
    },
    {
      id: 3,
      name: "Cotton",
      category: "Cash Crop",
      season: "Kharif",
      soilType: "Black",
      waterRequirement: "Medium",
      duration: "180-200 days",
      yield: "15-20 quintals/hectare",
      image: "/api/placeholder/300/200"
    },
    {
      id: 4,
      name: "Sugarcane",
      category: "Cash Crop",
      season: "Year Round",
      soilType: "Rich Loamy",
      waterRequirement: "High",
      duration: "12-18 months",
      yield: "600-800 quintals/hectare",
      image: "/api/placeholder/300/200"
    },
    {
      id: 5,
      name: "Tomato",
      category: "Vegetable",
      season: "Rabi",
      soilType: "Sandy Loam",
      waterRequirement: "Medium",
      duration: "70-80 days",
      yield: "300-400 quintals/hectare",
      image: "/api/placeholder/300/200"
    },
    {
      id: 6,
      name: "Potato",
      category: "Vegetable",
      season: "Rabi",
      soilType: "Sandy Loam",
      waterRequirement: "Medium",
      duration: "70-90 days",
      yield: "200-250 quintals/hectare",
      image: "/api/placeholder/300/200"
    }
  ];

  const categories = ["All", "Cereal", "Cash Crop", "Vegetable", "Pulse", "Oilseed"];
  const seasons = ["All", "Kharif", "Rabi", "Zaid", "Year Round"];

  const filteredCrops = crops.filter(crop => {
    const matchesSearch = crop.name.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesCategory = selectedCategory === 'All' || crop.category === selectedCategory;
    const matchesSeason = selectedSeason === 'All' || crop.season === selectedSeason;
    return matchesSearch && matchesCategory && matchesSeason;
  });

  return (
    <Container fluid className="py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold text-primary">
          <i className="bi bi-diagram-3 me-3"></i>
          Crop Management
        </h2>
        <Button variant="primary" onClick={() => setShowModal(true)}>
          <i className="bi bi-plus-circle me-2"></i>
          Add New Crop
        </Button>
      </div>

      {/* Search and Filters */}
      <Card className="mb-4 border-0 shadow-sm">
        <Card.Body>
          <Row className="g-3">
            <Col lg={4}>
              <InputGroup>
                <InputGroup.Text>
                  <i className="bi bi-search"></i>
                </InputGroup.Text>
                <Form.Control
                  type="text"
                  placeholder="Search crops..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                />
              </InputGroup>
            </Col>
            <Col lg={3}>
              <Form.Select
                value={selectedCategory}
                onChange={(e) => setSelectedCategory(e.target.value)}
              >
                {categories.map(category => (
                  <option key={category} value={category}>{category}</option>
                ))}
              </Form.Select>
            </Col>
            <Col lg={3}>
              <Form.Select
                value={selectedSeason}
                onChange={(e) => setSelectedSeason(e.target.value)}
              >
                {seasons.map(season => (
                  <option key={season} value={season}>{season}</option>
                ))}
              </Form.Select>
            </Col>
            <Col lg={2}>
              <Button variant="outline-secondary" className="w-100">
                <i className="bi bi-arrow-clockwise me-2"></i>
                Reset
              </Button>
            </Col>
          </Row>
        </Card.Body>
      </Card>

      {/* Crops Grid */}
      <Row className="g-4">
        {filteredCrops.map((crop) => (
          <Col key={crop.id} lg={4} md={6}>
            <Card className="h-100 border-0 shadow-sm crop-card">
              <div className="position-relative">
                <Card.Img 
                  variant="top" 
                  src={crop.image} 
                  alt={crop.name}
                  style={{ height: '200px', objectFit: 'cover' }}
                />
                <Badge 
                  bg="primary" 
                  className="position-absolute top-0 end-0 m-3"
                >
                  {crop.category}
                </Badge>
              </div>
              <Card.Body>
                <div className="d-flex justify-content-between align-items-start mb-3">
                  <h5 className="fw-bold text-primary mb-0">{crop.name}</h5>
                  <Badge bg="success">{crop.season}</Badge>
                </div>
                
                <div className="crop-details">
                  <div className="mb-2">
                    <small className="text-muted">
                      <i className="bi bi-geo-alt me-1"></i>
                      Soil: {crop.soilType}
                    </small>
                  </div>
                  <div className="mb-2">
                    <small className="text-muted">
                      <i className="bi bi-droplet me-1"></i>
                      Water: {crop.waterRequirement}
                    </small>
                  </div>
                  <div className="mb-2">
                    <small className="text-muted">
                      <i className="bi bi-clock me-1"></i>
                      Duration: {crop.duration}
                    </small>
                  </div>
                  <div className="mb-3">
                    <small className="text-muted">
                      <i className="bi bi-bar-chart me-1"></i>
                      Yield: {crop.yield}
                    </small>
                  </div>
                </div>
                
                <div className="d-grid gap-2">
                  <Button variant="primary" size="sm">
                    <i className="bi bi-info-circle me-2"></i>
                    View Details
                  </Button>
                  <Button variant="outline-success" size="sm">
                    <i className="bi bi-download me-2"></i>
                    Get Recommendations
                  </Button>
                </div>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      {filteredCrops.length === 0 && (
        <div className="text-center py-5">
          <i className="bi bi-search display-1 text-muted"></i>
          <h4 className="text-muted mt-3">No crops found</h4>
          <p className="text-muted">Try adjusting your search or filter criteria</p>
        </div>
      )}

      {/* Add Crop Modal */}
      <Modal show={showModal} onHide={() => setShowModal(false)} size="lg">
        <Modal.Header closeButton>
          <Modal.Title>
            <i className="bi bi-plus-circle me-2"></i>
            Add New Crop
          </Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form>
            <Row className="g-3">
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Crop Name</Form.Label>
                  <Form.Control type="text" placeholder="Enter crop name" />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Category</Form.Label>
                  <Form.Select>
                    <option>Select category</option>
                    <option>Cereal</option>
                    <option>Cash Crop</option>
                    <option>Vegetable</option>
                    <option>Pulse</option>
                    <option>Oilseed</option>
                  </Form.Select>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Season</Form.Label>
                  <Form.Select>
                    <option>Select season</option>
                    <option>Kharif</option>
                    <option>Rabi</option>
                    <option>Zaid</option>
                    <option>Year Round</option>
                  </Form.Select>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Soil Type</Form.Label>
                  <Form.Control type="text" placeholder="e.g., Loamy, Clay, Sandy" />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Water Requirement</Form.Label>
                  <Form.Select>
                    <option>Select water requirement</option>
                    <option>Low</option>
                    <option>Medium</option>
                    <option>High</option>
                  </Form.Select>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Duration</Form.Label>
                  <Form.Control type="text" placeholder="e.g., 120 days" />
                </Form.Group>
              </Col>
              <Col md={12}>
                <Form.Group>
                  <Form.Label>Description</Form.Label>
                  <Form.Control as="textarea" rows={3} placeholder="Enter crop description" />
                </Form.Group>
              </Col>
            </Row>
          </Form>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowModal(false)}>
            Cancel
          </Button>
          <Button variant="primary">
            <i className="bi bi-check-circle me-2"></i>
            Add Crop
          </Button>
        </Modal.Footer>
      </Modal>
    </Container>
  );
};

export default CropsPage;
