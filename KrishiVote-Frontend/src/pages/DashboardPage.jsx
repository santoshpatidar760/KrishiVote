import React from 'react';
import { 
  Container, 
  Row, 
  Col, 
  Card, 
  Button,
  Badge,
  ProgressBar,
  Alert
} from 'react-bootstrap';

const DashboardPage = () => {
  // Mock data - replace with actual data from Redux store
  const stats = {
    totalPolls: 156,
    activePolls: 23,
    totalVotes: 1247,
    userVotes: 42,
    totalFarmers: 10542,
    totalCrops: 89,
  };

  const recentPolls = [
    { id: 1, title: "Best Fertilizer for Wheat Crops", status: "Active", votes: 245 },
    { id: 2, title: "Organic vs Chemical Pesticides", status: "Closed", votes: 189 },
    { id: 3, title: "Irrigation Techniques in Summer", status: "Active", votes: 167 },
  ];

  return (
    <Container fluid className="py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold text-primary">
          <i className="bi bi-speedometer2 me-3"></i>
          CropVote Pro Dashboard
        </h2>
        <Badge bg="success" className="fs-6 px-3 py-2">
          <i className="bi bi-check-circle me-2"></i>
          System Healthy
        </Badge>
      </div>
      
      <Row className="g-4 mb-4">
        {/* Stats Cards */}
        <Col lg={3} md={6}>
          <Card className="h-100 border-0 shadow-sm">
            <Card.Body className="text-center">
              <div className="bg-primary text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-clipboard-data fs-4"></i>
              </div>
              <h6 className="text-muted text-uppercase mb-2">Total Polls</h6>
              <h3 className="fw-bold text-primary mb-1">{stats.totalPolls}</h3>
              <small className="text-success">
                <i className="bi bi-arrow-up me-1"></i>
                +12% this month
              </small>
            </Card.Body>
          </Card>
        </Col>
        
        <Col lg={3} md={6}>
          <Card className="h-100 border-0 shadow-sm">
            <Card.Body className="text-center">
              <div className="bg-success text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-bar-chart-line fs-4"></i>
              </div>
              <h6 className="text-muted text-uppercase mb-2">Active Polls</h6>
              <h3 className="fw-bold text-success mb-1">{stats.activePolls}</h3>
              <small className="text-success">
                <i className="bi bi-arrow-up me-1"></i>
                +8% this week
              </small>
            </Card.Body>
          </Card>
        </Col>
        
        <Col lg={3} md={6}>
          <Card className="h-100 border-0 shadow-sm">
            <Card.Body className="text-center">
              <div className="bg-warning text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-people fs-4"></i>
              </div>
              <h6 className="text-muted text-uppercase mb-2">Total Farmers</h6>
              <h3 className="fw-bold text-warning mb-1">{stats.totalFarmers}</h3>
              <small className="text-success">
                <i className="bi bi-arrow-up me-1"></i>
                +156 this month
              </small>
            </Card.Body>
          </Card>
        </Col>
        
        <Col lg={3} md={6}>
          <Card className="h-100 border-0 shadow-sm">
            <Card.Body className="text-center">
              <div className="bg-info text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-diagram-3 fs-4"></i>
              </div>
              <h6 className="text-muted text-uppercase mb-2">Total Crops</h6>
              <h3 className="fw-bold text-info mb-1">{stats.totalCrops}</h3>
              <small className="text-success">
                <i className="bi bi-arrow-up me-1"></i>
                +5 new varieties
              </small>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      <Row className="g-4">
        {/* Recent Polls */}
        <Col lg={8}>
          <Card className="h-100 border-0 shadow-sm">
            <Card.Header className="bg-transparent border-0 pb-0">
              <div className="d-flex justify-content-between align-items-center">
                <h5 className="fw-bold mb-0">
                  <i className="bi bi-clock-history me-2 text-primary"></i>
                  Recent Polls
                </h5>
                <Button variant="outline-primary" size="sm">
                  View All
                </Button>
              </div>
            </Card.Header>
            <Card.Body>
              {recentPolls.map((poll) => (
                <div key={poll.id} className="d-flex justify-content-between align-items-center py-3 border-bottom">
                  <div>
                    <h6 className="mb-1">{poll.title}</h6>
                    <small className="text-muted">
                      <i className="bi bi-people me-1"></i>
                      {poll.votes} votes
                    </small>
                  </div>
                  <Badge bg={poll.status === 'Active' ? 'success' : 'secondary'}>
                    {poll.status}
                  </Badge>
                </div>
              ))}
            </Card.Body>
          </Card>
        </Col>
        
        {/* Quick Actions */}
        <Col lg={4}>
          <Card className="h-100 border-0 shadow-sm">
            <Card.Header className="bg-transparent border-0 pb-0">
              <h5 className="fw-bold mb-0">
                <i className="bi bi-lightning me-2 text-primary"></i>
                Quick Actions
              </h5>
            </Card.Header>
            <Card.Body>
              <div className="d-grid gap-3">
                <Button variant="primary" className="text-start">
                  <i className="bi bi-plus-circle me-2"></i>
                  Create New Poll
                </Button>
                <Button variant="outline-success" className="text-start">
                  <i className="bi bi-graph-up me-2"></i>
                  View Analytics
                </Button>
                <Button variant="outline-warning" className="text-start">
                  <i className="bi bi-diagram-3 me-2"></i>
                  Crop Recommendations
                </Button>
                <Button variant="outline-info" className="text-start">
                  <i className="bi bi-person-gear me-2"></i>
                  Update Profile
                </Button>
              </div>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {/* Performance Overview */}
      <Row className="g-4 mt-2">
        <Col md={6}>
          <Card className="border-0 shadow-sm">
            <Card.Header className="bg-transparent border-0">
              <h5 className="fw-bold mb-0">
                <i className="bi bi-graph-up me-2 text-success"></i>
                Engagement Overview
              </h5>
            </Card.Header>
            <Card.Body>
              <div className="mb-4">
                <div className="d-flex justify-content-between mb-2">
                  <span>Poll Participation</span>
                  <span className="fw-bold">78%</span>
                </div>
                <ProgressBar now={78} variant="success" className="mb-3" />
              </div>
              
              <div className="mb-4">
                <div className="d-flex justify-content-between mb-2">
                  <span>Community Activity</span>
                  <span className="fw-bold">65%</span>
                </div>
                <ProgressBar now={65} variant="primary" className="mb-3" />
              </div>
              
              <div>
                <div className="d-flex justify-content-between mb-2">
                  <span>System Usage</span>
                  <span className="fw-bold">92%</span>
                </div>
                <ProgressBar now={92} variant="warning" />
              </div>
            </Card.Body>
          </Card>
        </Col>

        <Col md={6}>
          <Card className="border-0 shadow-sm">
            <Card.Header className="bg-transparent border-0">
              <h5 className="fw-bold mb-0">
                <i className="bi bi-bell me-2 text-warning"></i>
                Recent Notifications
              </h5>
            </Card.Header>
            <Card.Body>
              <Alert variant="info" className="mb-3">
                <i className="bi bi-info-circle me-2"></i>
                New poll "Monsoon Crop Planning" is now active
              </Alert>
              <Alert variant="success" className="mb-3">
                <i className="bi bi-check-circle me-2"></i>
                Your crop recommendation updated successfully
              </Alert>
              <Alert variant="warning" className="mb-0">
                <i className="bi bi-exclamation-triangle me-2"></i>
                Weather alert: Heavy rain expected this week
              </Alert>
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
};

export default DashboardPage;
