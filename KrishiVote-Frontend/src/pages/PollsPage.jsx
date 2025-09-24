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
  ProgressBar,
  Modal,
  Tab,
  Tabs
} from 'react-bootstrap';

const PollsPage = () => {
  const [searchTerm, setSearchTerm] = useState('');
  const [activeTab, setActiveTab] = useState('active');
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [showVoteModal, setShowVoteModal] = useState(false);
  const [selectedPoll, setSelectedPoll] = useState(null);

  // Mock poll data
  const polls = [
    {
      id: 1,
      title: "Best Fertilizer for Wheat Crops in Winter Season",
      description: "Which fertilizer gives the best yield for wheat crops during winter?",
      category: "Crop Management",
      status: "Active",
      totalVotes: 245,
      timeLeft: "5 days",
      createdBy: "Agricultural Expert",
      createdAt: "2024-01-15",
      options: [
        { id: 1, text: "Urea (46% N)", votes: 98, percentage: 40 },
        { id: 2, text: "DAP (18-46-0)", votes: 74, percentage: 30 },
        { id: 3, text: "NPK (12-32-16)", votes: 49, percentage: 20 },
        { id: 4, text: "Organic Compost", votes: 24, percentage: 10 }
      ]
    },
    {
      id: 2,
      title: "Organic vs Chemical Pesticides Effectiveness",
      description: "Share your experience with organic and chemical pesticides",
      category: "Pest Control",
      status: "Active",
      totalVotes: 189,
      timeLeft: "3 days",
      createdBy: "Farmer Community",
      createdAt: "2024-01-12",
      options: [
        { id: 1, text: "Organic pesticides are better", votes: 76, percentage: 40 },
        { id: 2, text: "Chemical pesticides are more effective", votes: 57, percentage: 30 },
        { id: 3, text: "Combination of both works best", votes: 38, percentage: 20 },
        { id: 4, text: "Depends on crop type", votes: 18, percentage: 10 }
      ]
    },
    {
      id: 3,
      title: "Best Irrigation Method for Water Conservation",
      description: "Which irrigation method saves the most water while maintaining crop yield?",
      category: "Water Management",
      status: "Closed",
      totalVotes: 312,
      timeLeft: "Closed",
      createdBy: "Water Conservation Board",
      createdAt: "2024-01-05",
      options: [
        { id: 1, text: "Drip Irrigation", votes: 156, percentage: 50 },
        { id: 2, text: "Sprinkler System", votes: 94, percentage: 30 },
        { id: 3, text: "Furrow Irrigation", votes: 37, percentage: 12 },
        { id: 4, text: "Flood Irrigation", votes: 25, percentage: 8 }
      ]
    }
  ];

  const filteredPolls = polls.filter(poll => {
    const matchesSearch = poll.title.toLowerCase().includes(searchTerm.toLowerCase()) ||
                         poll.description.toLowerCase().includes(searchTerm.toLowerCase());
    const matchesStatus = activeTab === 'all' || 
                         (activeTab === 'active' && poll.status === 'Active') ||
                         (activeTab === 'closed' && poll.status === 'Closed');
    return matchesSearch && matchesStatus;
  });

  const handleVote = (poll) => {
    setSelectedPoll(poll);
    setShowVoteModal(true);
  };

  return (
    <Container fluid className="py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold text-primary">
          <i className="bi bi-clipboard-data me-3"></i>
          Community Polls
        </h2>
        <Button variant="primary" onClick={() => setShowCreateModal(true)}>
          <i className="bi bi-plus-circle me-2"></i>
          Create Poll
        </Button>
      </div>

      {/* Search and Tabs */}
      <Card className="mb-4 border-0 shadow-sm">
        <Card.Body>
          <Row className="g-3 align-items-center">
            <Col lg={6}>
              <InputGroup>
                <InputGroup.Text>
                  <i className="bi bi-search"></i>
                </InputGroup.Text>
                <Form.Control
                  type="text"
                  placeholder="Search polls..."
                  value={searchTerm}
                  onChange={(e) => setSearchTerm(e.target.value)}
                />
              </InputGroup>
            </Col>
            <Col lg={6}>
              <Tabs 
                activeKey={activeTab} 
                onSelect={(k) => setActiveTab(k || 'active')}
                className="border-0"
              >
                <Tab eventKey="active" title="Active Polls">
                </Tab>
                <Tab eventKey="closed" title="Closed Polls">
                </Tab>
                <Tab eventKey="all" title="All Polls">
                </Tab>
              </Tabs>
            </Col>
          </Row>
        </Card.Body>
      </Card>

      {/* Polls List */}
      <Row className="g-4">
        {filteredPolls.map((poll) => (
          <Col key={poll.id} lg={6} xl={4}>
            <Card className="h-100 border-0 shadow-sm poll-card">
              <Card.Header className="bg-transparent border-0 pb-0">
                <div className="d-flex justify-content-between align-items-start">
                  <Badge bg={poll.status === 'Active' ? 'success' : 'secondary'}>
                    {poll.status}
                  </Badge>
                  <small className="text-muted">
                    <i className="bi bi-clock me-1"></i>
                    {poll.timeLeft}
                  </small>
                </div>
              </Card.Header>
              <Card.Body>
                <h5 className="fw-bold text-primary mb-3">{poll.title}</h5>
                <p className="text-muted mb-3">{poll.description}</p>
                
                <div className="mb-3">
                  <Badge bg="info" className="me-2">{poll.category}</Badge>
                  <small className="text-muted">
                    <i className="bi bi-person me-1"></i>
                    {poll.createdBy}
                  </small>
                </div>

                {/* Vote Statistics */}
                <div className="mb-3">
                  <div className="d-flex justify-content-between mb-2">
                    <span className="fw-bold">Top Choice:</span>
                    <span>{poll.options[0].text}</span>
                  </div>
                  <ProgressBar 
                    now={poll.options[0].percentage} 
                    variant="primary" 
                    className="mb-2"
                  />
                  <small className="text-muted">
                    <i className="bi bi-people me-1"></i>
                    {poll.totalVotes} total votes
                  </small>
                </div>

                <div className="d-grid gap-2">
                  {poll.status === 'Active' ? (
                    <Button 
                      variant="primary" 
                      onClick={() => handleVote(poll)}
                    >
                      <i className="bi bi-hand-thumbs-up me-2"></i>
                      Vote Now
                    </Button>
                  ) : (
                    <Button variant="outline-primary">
                      <i className="bi bi-bar-chart me-2"></i>
                      View Results
                    </Button>
                  )}
                </div>
              </Card.Body>
            </Card>
          </Col>
        ))}
      </Row>

      {filteredPolls.length === 0 && (
        <div className="text-center py-5">
          <i className="bi bi-clipboard-x display-1 text-muted"></i>
          <h4 className="text-muted mt-3">No polls found</h4>
          <p className="text-muted">Try adjusting your search criteria</p>
        </div>
      )}

      {/* Create Poll Modal */}
      <Modal show={showCreateModal} onHide={() => setShowCreateModal(false)} size="lg">
        <Modal.Header closeButton>
          <Modal.Title>
            <i className="bi bi-plus-circle me-2"></i>
            Create New Poll
          </Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form>
            <Row className="g-3">
              <Col md={12}>
                <Form.Group>
                  <Form.Label>Poll Title</Form.Label>
                  <Form.Control type="text" placeholder="Enter poll title" />
                </Form.Group>
              </Col>
              <Col md={12}>
                <Form.Group>
                  <Form.Label>Description</Form.Label>
                  <Form.Control as="textarea" rows={3} placeholder="Describe your poll" />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Category</Form.Label>
                  <Form.Select>
                    <option>Select category</option>
                    <option>Crop Management</option>
                    <option>Pest Control</option>
                    <option>Water Management</option>
                    <option>Soil Management</option>
                    <option>Equipment</option>
                    <option>Market Trends</option>
                  </Form.Select>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group>
                  <Form.Label>Duration (days)</Form.Label>
                  <Form.Control type="number" placeholder="7" min="1" max="30" />
                </Form.Group>
              </Col>
              <Col md={12}>
                <Form.Label>Poll Options</Form.Label>
                <Form.Control type="text" placeholder="Option 1" className="mb-2" />
                <Form.Control type="text" placeholder="Option 2" className="mb-2" />
                <Form.Control type="text" placeholder="Option 3" className="mb-2" />
                <Form.Control type="text" placeholder="Option 4" />
              </Col>
            </Row>
          </Form>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowCreateModal(false)}>
            Cancel
          </Button>
          <Button variant="primary">
            <i className="bi bi-check-circle me-2"></i>
            Create Poll
          </Button>
        </Modal.Footer>
      </Modal>

      {/* Vote Modal */}
      <Modal show={showVoteModal} onHide={() => setShowVoteModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>
            <i className="bi bi-hand-thumbs-up me-2"></i>
            Cast Your Vote
          </Modal.Title>
        </Modal.Header>
        <Modal.Body>
          {selectedPoll && (
            <>
              <h5 className="fw-bold mb-3">{selectedPoll.title}</h5>
              <p className="text-muted mb-4">{selectedPoll.description}</p>
              
              <Form>
                {selectedPoll.options.map((option) => (
                  <Form.Check
                    key={option.id}
                    type="radio"
                    name="pollOption"
                    label={option.text}
                    id={`option-${option.id}`}
                    className="mb-3 p-3 border rounded"
                  />
                ))}
              </Form>
            </>
          )}
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowVoteModal(false)}>
            Cancel
          </Button>
          <Button variant="primary">
            <i className="bi bi-check-circle me-2"></i>
            Submit Vote
          </Button>
        </Modal.Footer>
      </Modal>
    </Container>
  );
};

export default PollsPage;
