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
  Table,
  Modal,
  Pagination
} from 'react-bootstrap';

const FarmersPage = () => {
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedState, setSelectedState] = useState('All');
  const [showModal, setShowModal] = useState(false);
  const [selectedFarmer, setSelectedFarmer] = useState(null);
  const [currentPage, setCurrentPage] = useState(1);

  // Mock farmer data
  const farmers = [
    {
      id: 1,
      name: "Rajesh Kumar",
      email: "rajesh.kumar@email.com",
      phone: "+91 9876543210",
      state: "Punjab",
      district: "Ludhiana",
      farmSize: "5.2 acres",
      primaryCrops: ["Wheat", "Rice"],
      joinDate: "2023-05-15",
      pollsParticipated: 23,
      status: "Active",
      verification: "Verified"
    },
    {
      id: 2,
      name: "Priya Sharma",
      email: "priya.sharma@email.com",
      phone: "+91 9876543211",
      state: "Maharashtra",
      district: "Pune",
      farmSize: "3.8 acres",
      primaryCrops: ["Cotton", "Sugarcane"],
      joinDate: "2023-04-22",
      pollsParticipated: 18,
      status: "Active",
      verification: "Verified"
    },
    {
      id: 3,
      name: "Suresh Patel",
      email: "suresh.patel@email.com",
      phone: "+91 9876543212",
      state: "Gujarat",
      district: "Ahmedabad",
      farmSize: "7.5 acres",
      primaryCrops: ["Cotton", "Groundnut"],
      joinDate: "2023-03-10",
      pollsParticipated: 31,
      status: "Active",
      verification: "Pending"
    },
    {
      id: 4,
      name: "Meera Devi",
      email: "meera.devi@email.com",
      phone: "+91 9876543213",
      state: "Rajasthan",
      district: "Jaipur",
      farmSize: "2.3 acres",
      primaryCrops: ["Wheat", "Mustard"],
      joinDate: "2023-06-08",
      pollsParticipated: 12,
      status: "Active",
      verification: "Verified"
    },
    {
      id: 5,
      name: "Arjun Singh",
      email: "arjun.singh@email.com",
      phone: "+91 9876543214",
      state: "Uttar Pradesh",
      district: "Meerut",
      farmSize: "4.1 acres",
      primaryCrops: ["Sugarcane", "Potato"],
      joinDate: "2023-02-28",
      pollsParticipated: 27,
      status: "Inactive",
      verification: "Verified"
    }
  ];

  const states = ["All", "Punjab", "Maharashtra", "Gujarat", "Rajasthan", "Uttar Pradesh"];

  const filteredFarmers = farmers.filter(farmer => {
    const matchesSearch = farmer.name.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         farmer.email.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         farmer.district.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesState = selectedState === 'All' || farmer.state === selectedState;
    return matchesSearch && matchesState;
  });

  const itemsPerPage = 10;
  const totalPages = Math.ceil(filteredFarmers.length / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const currentFarmers = filteredFarmers.slice(startIndex, startIndex + itemsPerPage);

  const handleViewDetails = (farmer) => {
    setSelectedFarmer(farmer);
    setShowModal(true);
  };

  return (
    <Container fluid className="py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold text-primary">
          <i className="bi bi-people me-3"></i>
          Farmers Management
        </h2>
        <div className="d-flex gap-2">
          <Button variant="outline-primary">
            <i className="bi bi-download me-2"></i>
            Export Data
          </Button>
          <Button variant="primary">
            <i className="bi bi-plus-circle me-2"></i>
            Add Farmer
          </Button>
        </div>
      </div>

      {/* Statistics Cards */}
      <Row className="g-4 mb-4">
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center">
            <Card.Body>
              <div className="bg-primary text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-people fs-4"></i>
              </div>
              <h3 className="fw-bold text-primary">{farmers.length}</h3>
              <p className="text-muted mb-0">Total Farmers</p>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center">
            <Card.Body>
              <div className="bg-success text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-check-circle fs-4"></i>
              </div>
              <h3 className="fw-bold text-success">
                {farmers.filter(f => f.status === 'Active').length}
              </h3>
              <p className="text-muted mb-0">Active Farmers</p>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center">
            <Card.Body>
              <div className="bg-warning text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-patch-check fs-4"></i>
              </div>
              <h3 className="fw-bold text-warning">
                {farmers.filter(f => f.verification === 'Verified').length}
              </h3>
              <p className="text-muted mb-0">Verified Farmers</p>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center">
            <Card.Body>
              <div className="bg-info text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-clipboard-data fs-4"></i>
              </div>
              <h3 className="fw-bold text-info">
                {farmers.reduce((sum, f) => sum + f.pollsParticipated, 0)}
              </h3>
              <p className="text-muted mb-0">Total Poll Votes</p>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {/* Search and Filters */}
      <Card className="mb-4 border-0 shadow-sm">
        <Card.Body>
          <Row className="g-3">
            <Col lg={6}>
              <InputGroup>
                <InputGroup.Text>
                  <i className="bi bi-search"></i>
                </InputGroup.Text>
                <Form.Control
                  type="text"
                  placeholder="Search farmers by name, email, or district..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                />
              </InputGroup>
            </Col>
            <Col lg={3}>
              <Form.Select
                value={selectedState}
                onChange={(e) => setSelectedState(e.target.value)}
              >
                {states.map(state => (
                  <option key={state} value={state}>{state}</option>
                ))}
              </Form.Select>
            </Col>
            <Col lg={3}>
              <Button variant="outline-secondary" className="w-100">
                <i className="bi bi-arrow-clockwise me-2"></i>
                Reset Filters
              </Button>
            </Col>
          </Row>
        </Card.Body>
      </Card>

      {/* Farmers Table */}
      <Card className="border-0 shadow-sm">
        <Card.Body className="p-0">
          <Table responsive hover className="mb-0">
            <thead className="bg-light">
              <tr>
                <th className="border-0 px-4 py-3">Farmer</th>
                <th className="border-0 px-4 py-3">Location</th>
                <th className="border-0 px-4 py-3">Farm Details</th>
                <th className="border-0 px-4 py-3">Engagement</th>
                <th className="border-0 px-4 py-3">Status</th>
                <th className="border-0 px-4 py-3">Actions</th>
              </tr>
            </thead>
            <tbody>
              {currentFarmers.map((farmer) => (
                <tr key={farmer.id}>
                  <td className="px-4 py-3">
                    <div>
                      <h6 className="mb-1 fw-bold">{farmer.name}</h6>
                      <small className="text-muted">{farmer.email}</small>
                      <br />
                      <small className="text-muted">{farmer.phone}</small>
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <div>
                      <span className="fw-bold">{farmer.state}</span>
                      <br />
                      <small className="text-muted">{farmer.district}</small>
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <div>
                      <span className="fw-bold">{farmer.farmSize}</span>
                      <br />
                      <small className="text-muted">
                        {farmer.primaryCrops.join(', ')}
                      </small>
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <div>
                      <span className="fw-bold">{farmer.pollsParticipated}</span> polls
                      <br />
                      <small className="text-muted">
                        Joined: {new Date(farmer.joinDate).toLocaleDateString()}
                      </small>
                    </div>
                  </td>
                  <td className="px-4 py-3">
                    <Badge bg={farmer.status === 'Active' ? 'success' : 'secondary'} className="mb-1">
                      {farmer.status}
                    </Badge>
                    <br />
                    <Badge bg={farmer.verification === 'Verified' ? 'primary' : 'warning'}>
                      {farmer.verification}
                    </Badge>
                  </td>
                  <td className="px-4 py-3">
                    <div className="d-flex gap-2">
                      <Button 
                        variant="outline-primary" 
                        size="sm"
                        onClick={() => handleViewDetails(farmer)}
                      >
                        <i className="bi bi-eye"></i>
                      </Button>
                      <Button variant="outline-success" size="sm">
                        <i className="bi bi-pencil"></i>
                      </Button>
                      <Button variant="outline-danger" size="sm">
                        <i className="bi bi-trash"></i>
                      </Button>
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </Table>
        </Card.Body>
        
        {totalPages > 1 && (
          <Card.Footer className="bg-transparent border-0">
            <div className="d-flex justify-content-between align-items-center">
              <span className="text-muted">
                Showing {startIndex + 1} to {Math.min(startIndex + itemsPerPage, filteredFarmers.length)} of {filteredFarmers.length} farmers
              </span>
              <Pagination className="mb-0">
                <Pagination.Prev 
                  disabled={currentPage === 1}
                  onClick={() => setCurrentPage(currentPage - 1)}
                />
                {[...Array(totalPages)].map((_, i) => (
                  <Pagination.Item
                    key={i + 1}
                    active={i + 1 === currentPage}
                    onClick={() => setCurrentPage(i + 1)}
                  >
                    {i + 1}
                  </Pagination.Item>
                ))}
                <Pagination.Next 
                  disabled={currentPage === totalPages}
                  onClick={() => setCurrentPage(currentPage + 1)}
                />
              </Pagination>
            </div>
          </Card.Footer>
        )}
      </Card>

      {/* Farmer Details Modal */}
      <Modal show={showModal} onHide={() => setShowModal(false)} size="lg">
        <Modal.Header closeButton>
          <Modal.Title>
            <i className="bi bi-person-circle me-2"></i>
            Farmer Details
          </Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {selectedFarmer && (
            <Row className="g-3">
              <Col md={6}>
                <h6 className="text-muted">Personal Information</h6>
                <p><strong>Name:</strong> {selectedFarmer.name}</p>
                <p><strong>Email:</strong> {selectedFarmer.email}</p>
                <p><strong>Phone:</strong> {selectedFarmer.phone}</p>
              </Col>
              <Col md={6}>
                <h6 className="text-muted">Location</h6>
                <p><strong>State:</strong> {selectedFarmer.state}</p>
                <p><strong>District:</strong> {selectedFarmer.district}</p>
              </Col>
              <Col md={6}>
                <h6 className="text-muted">Farm Details</h6>
                <p><strong>Farm Size:</strong> {selectedFarmer.farmSize}</p>
                <p><strong>Primary Crops:</strong> {selectedFarmer.primaryCrops.join(', ')}</p>
              </Col>
              <Col md={6}>
                <h6 className="text-muted">Activity</h6>
                <p><strong>Join Date:</strong> {new Date(selectedFarmer.joinDate).toLocaleDateString()}</p>
                <p><strong>Polls Participated:</strong> {selectedFarmer.pollsParticipated}</p>
                <p><strong>Status:</strong> 
                  <Badge bg={selectedFarmer.status === 'Active' ? 'success' : 'secondary'} className="ms-2">
                    {selectedFarmer.status}
                  </Badge>
                </p>
                <p><strong>Verification:</strong> 
                  <Badge bg={selectedFarmer.verification === 'Verified' ? 'primary' : 'warning'} className="ms-2">
                    {selectedFarmer.verification}
                  </Badge>
                </p>
              </Col>
            </Row>
          )}
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowModal(false)}>
            Close
          </Button>
          <Button variant="primary">
            <i className="bi bi-pencil me-2"></i>
            Edit Farmer
          </Button>
        </Modal.Footer>
      </Modal>
    </Container>
  );
};

export default FarmersPage;
