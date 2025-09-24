import React from 'react';
import { Container, Row, Col, Button, Card } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';

const HomePage = () => {
  const navigate = useNavigate();

  return (
    <div className="homepage-container">
      {/* Hero Section */}
      <section className="hero-section bg-primary text-white py-5">
        <Container>
          <Row className="align-items-center min-vh-50">
            <Col lg={6}>
              <div className="hero-content">
                <h1 className="display-4 fw-bold mb-4">
                  Welcome to <span className="text-warning">CropVote Pro</span>
                </h1>
                <p className="lead mb-4">
                  Empowering farmers through intelligent polling, crop advisory, and data-driven agricultural insights. 
                  Join our community of modern farmers making informed decisions together.
                </p>
                <div className="d-flex gap-3 flex-wrap">
                  <Button 
                    variant="warning" 
                    size="lg" 
                    onClick={() => navigate('/register')}
                    className="px-4"
                  >
                    <i className="bi bi-person-plus me-2"></i>
                    Get Started
                  </Button>
                  <Button 
                    variant="outline-light" 
                    size="lg" 
                    onClick={() => navigate('/login')}
                    className="px-4"
                  >
                    <i className="bi bi-box-arrow-in-right me-2"></i>
                    Sign In
                  </Button>
                </div>
              </div>
            </Col>
            <Col lg={6} className="text-center">
              <div className="hero-image">
                <i className="bi bi-diagram-3 display-1 text-warning"></i>
                <div className="mt-3">
                  <i className="bi bi-people-fill fs-1 text-light me-3"></i>
                  <i className="bi bi-bar-chart-fill fs-1 text-warning me-3"></i>
                  <i className="bi bi-geo-alt-fill fs-1 text-light"></i>
                </div>
              </div>
            </Col>
          </Row>
        </Container>
      </section>

      {/* Features Section */}
      <section className="features-section py-5">
        <Container>
          <Row className="text-center mb-5">
            <Col>
              <h2 className="display-5 fw-bold text-primary mb-3">
                Why Choose CropVote Pro?
              </h2>
              <p className="lead text-muted">
                Comprehensive agricultural intelligence platform designed for modern farming
              </p>
            </Col>
          </Row>
          
          <Row className="g-4">
            <Col md={6} lg={3}>
              <Card className="h-100 border-0 shadow-sm text-center">
                <Card.Body className="p-4">
                  <div className="feature-icon bg-primary text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" style={{width: '60px', height: '60px'}}>
                    <i className="bi bi-chat-square-dots fs-4"></i>
                  </div>
                  <h5 className="fw-bold mb-3">Smart Polling</h5>
                  <p className="text-muted">
                    Participate in intelligent polls to share experiences and learn from fellow farmers
                  </p>
                </Card.Body>
              </Card>
            </Col>
            
            <Col md={6} lg={3}>
              <Card className="h-100 border-0 shadow-sm text-center">
                <Card.Body className="p-4">
                  <div className="feature-icon bg-success text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" style={{width: '60px', height: '60px'}}>
                    <i className="bi bi-diagram-3 fs-4"></i>
                  </div>
                  <h5 className="fw-bold mb-3">Crop Advisory</h5>
                  <p className="text-muted">
                    Get personalized crop recommendations based on soil, weather, and market data
                  </p>
                </Card.Body>
              </Card>
            </Col>
            
            <Col md={6} lg={3}>
              <Card className="h-100 border-0 shadow-sm text-center">
                <Card.Body className="p-4">
                  <div className="feature-icon bg-warning text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" style={{width: '60px', height: '60px'}}>
                    <i className="bi bi-bar-chart-line fs-4"></i>
                  </div>
                  <h5 className="fw-bold mb-3">Analytics</h5>
                  <p className="text-muted">
                    Access detailed analytics and insights to optimize your farming decisions
                  </p>
                </Card.Body>
              </Card>
            </Col>
            
            <Col md={6} lg={3}>
              <Card className="h-100 border-0 shadow-sm text-center">
                <Card.Body className="p-4">
                  <div className="feature-icon bg-info text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" style={{width: '60px', height: '60px'}}>
                    <i className="bi bi-people fs-4"></i>
                  </div>
                  <h5 className="fw-bold mb-3">Community</h5>
                  <p className="text-muted">
                    Connect with thousands of farmers and agricultural experts nationwide
                  </p>
                </Card.Body>
              </Card>
            </Col>
          </Row>
        </Container>
      </section>

      {/* Stats Section */}
      <section className="stats-section bg-light py-5">
        <Container>
          <Row className="text-center g-4">
            <Col md={3}>
              <div className="stat-item">
                <h3 className="display-4 fw-bold text-primary mb-2">10K+</h3>
                <p className="text-muted mb-0">Active Farmers</p>
              </div>
            </Col>
            <Col md={3}>
              <div className="stat-item">
                <h3 className="display-4 fw-bold text-success mb-2">500+</h3>
                <p className="text-muted mb-0">Crop Varieties</p>
              </div>
            </Col>
            <Col md={3}>
              <div className="stat-item">
                <h3 className="display-4 fw-bold text-warning mb-2">1M+</h3>
                <p className="text-muted mb-0">Polls Completed</p>
              </div>
            </Col>
            <Col md={3}>
              <div className="stat-item">
                <h3 className="display-4 fw-bold text-info mb-2">95%</h3>
                <p className="text-muted mb-0">Success Rate</p>
              </div>
            </Col>
          </Row>
        </Container>
      </section>

      {/* CTA Section */}
      <section className="cta-section bg-primary text-white py-5">
        <Container>
          <Row className="text-center">
            <Col>
              <h2 className="display-5 fw-bold mb-3">Ready to Transform Your Farming?</h2>
              <p className="lead mb-4">
                Join thousands of farmers who are already using CropVote Pro to make smarter farming decisions
              </p>
              <Button 
                variant="warning" 
                size="lg" 
                onClick={() => navigate('/register')}
                className="px-5"
              >
                <i className="bi bi-rocket-takeoff me-2"></i>
                Start Your Journey
              </Button>
            </Col>
          </Row>
        </Container>
      </section>
    </div>
  );
};

export default HomePage;
