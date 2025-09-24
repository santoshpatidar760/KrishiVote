import React from 'react';
import { Container, Row, Col } from 'react-bootstrap';

const Footer = () => {
  const currentYear = new Date().getFullYear();

  return (
    <footer className="footer-custom mt-auto">
      <Container>
        <Row>
          <Col md={4} className="mb-3">
            <h6 className="text-gradient mb-3">
              <i className="bi bi-arrow-up-right-circle-fill me-2"></i>
              CropVote Pro
            </h6>
            <p className="text-muted">
              Empowering farmers through smart voting and crop predictions. 
              Building a sustainable agricultural future together.
            </p>
            <div className="d-flex gap-3">
              <a href="#" className="text-muted">
                <i className="bi bi-facebook fs-5"></i>
              </a>
              <a href="#" className="text-muted">
                <i className="bi bi-twitter fs-5"></i>
              </a>
              <a href="#" className="text-muted">
                <i className="bi bi-instagram fs-5"></i>
              </a>
              <a href="#" className="text-muted">
                <i className="bi bi-linkedin fs-5"></i>
              </a>
            </div>
          </Col>
          
          <Col md={2} className="mb-3">
            <h6 className="text-white">Platform</h6>
            <div className="footer-links">
              <div><a href="/app/dashboard">Dashboard</a></div>
              <div><a href="/app/polls">Voting System</a></div>
              <div><a href="/app/crops">Crop Management</a></div>
              <div><a href="/app/analytics">Analytics</a></div>
            </div>
          </Col>
          
          <Col md={2} className="mb-3">
            <h6 className="text-white">Resources</h6>
            <div className="footer-links">
              <div><a href="/app/weather">Weather</a></div>
              <div><a href="/app/market">Market Prices</a></div>
              <div><a href="/app/learning">Learning Center</a></div>
              <div><a href="/app/community">Community</a></div>
            </div>
          </Col>
          
          <Col md={2} className="mb-3">
            <h6 className="text-white">Support</h6>
            <div className="footer-links">
              <div><a href="/app/help">Help Center</a></div>
              <div><a href="/app/contact">Contact Us</a></div>
              <div><a href="/app/feedback">Feedback</a></div>
              <div><a href="/app/docs">Documentation</a></div>
            </div>
          </Col>
          
          <Col md={2} className="mb-3">
            <h6 className="text-white">Legal</h6>
            <div className="footer-links">
              <div><a href="/privacy">Privacy Policy</a></div>
              <div><a href="/terms">Terms of Service</a></div>
              <div><a href="/cookies">Cookie Policy</a></div>
              <div><a href="/security">Security</a></div>
            </div>
          </Col>
        </Row>
        
        <hr className="my-4" />
        
        <Row className="align-items-center">
          <Col md={6}>
            <p className="text-muted mb-0">
              © {currentYear} CropVote Pro. All rights reserved.
            </p>
          </Col>
          <Col md={6} className="text-md-end">
            <div className="d-flex justify-content-md-end gap-3">
              <span className="text-muted">
                <i className="bi bi-shield-check me-1"></i>
                Secure Platform
              </span>
              <span className="text-muted">
                <i className="bi bi-award me-1"></i>
                Trusted by 10,000+ Farmers
              </span>
            </div>
          </Col>
        </Row>
      </Container>
    </footer>
  );
};

export default Footer;
