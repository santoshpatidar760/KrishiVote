import React, { useState } from 'react';
import { Outlet } from 'react-router-dom';
import { Container, Row, Col } from 'react-bootstrap';
import Header from './Header';
import Sidebar from './Sidebar';
import Footer from './Footer';

const Layout = () => {
  const [sidebarOpen, setSidebarOpen] = useState(false);

  const toggleSidebar = () => {
    setSidebarOpen(!sidebarOpen);
  };

  return (
    <div className="d-flex flex-column min-vh-100">
      <Header toggleSidebar={toggleSidebar} />
      
      <Container fluid className="flex-grow-1 p-0">
        <Row className="g-0">
          <Col md={3} lg={2} className="d-none d-md-block">
            <Sidebar />
          </Col>
          
          {/* Mobile Sidebar Overlay */}
          {sidebarOpen && (
            <>
              <div 
                className="position-fixed top-0 start-0 w-100 h-100 bg-dark bg-opacity-50 d-md-none" 
                style={{ zIndex: 1040 }}
                onClick={toggleSidebar}
              />
              <div 
                className={`position-fixed top-0 start-0 h-100 d-md-none slide-in-left ${sidebarOpen ? 'show' : ''}`}
                style={{ zIndex: 1050, width: '280px' }}
              >
                <Sidebar />
              </div>
            </>
          )}
          
          <Col md={9} lg={10} className="main-content">
            <div className="p-4" style={{ minHeight: 'calc(100vh - 140px)' }}>
              <Outlet />
            </div>
          </Col>
        </Row>
      </Container>
      
      <Footer />
    </div>
  );
};

export default Layout;
