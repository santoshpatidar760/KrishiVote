import React from 'react';
import { Navbar, Nav, NavDropdown, Button, Container } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { useSelector, useDispatch } from 'react-redux';
import { logout } from '../../store/slices/authSlice';

const Header = ({ toggleSidebar }) => {
  const navigate = useNavigate();
  const dispatch = useDispatch();
  const { user, isAuthenticated } = useSelector((state) => state.auth);

  const handleLogout = () => {
    dispatch(logout());
    navigate('/');
  };

  return (
    <Navbar expand="lg" className="navbar-custom" variant="dark" fixed="top">
      <Container fluid>
        {/* Mobile Menu Toggle */}
        <Button
          variant="outline-light"
          className="d-md-none me-3"
          onClick={toggleSidebar}
        >
          <i className="bi bi-list"></i>
        </Button>

        {/* Logo */}
        <Navbar.Brand href="/" className="logo">
          <i className="bi bi-arrow-up-right-circle-fill"></i>
          CropVote Pro
        </Navbar.Brand>

        <Navbar.Toggle aria-controls="basic-navbar-nav" />
        <Navbar.Collapse id="basic-navbar-nav">
          <Nav className="me-auto">
            {/* Search Bar */}
            <div className="d-flex ms-3">
              <div className="input-group" style={{ width: '300px' }}>
                <span className="input-group-text">
                  <i className="bi bi-search"></i>
                </span>
                <input
                  type="text"
                  className="form-control"
                  placeholder="Search polls, crops, farmers..."
                />
              </div>
            </div>
          </Nav>

          <Nav>
            {/* Notifications */}
            <Nav.Link href="/app/notifications" className="position-relative">
              <i className="bi bi-bell text-white fs-5"></i>
              <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-danger">
                3
              </span>
            </Nav.Link>

            {/* Messages */}
            <Nav.Link href="/app/messages" className="position-relative">
              <i className="bi bi-chat-dots text-white fs-5"></i>
              <span className="position-absolute top-0 start-100 translate-middle badge rounded-pill bg-success">
                5
              </span>
            </Nav.Link>

            {/* User Dropdown */}
            {isAuthenticated ? (
              <NavDropdown
                title={
                  <span className="text-white">
                    <i className="bi bi-person-circle me-2"></i>
                    {user?.firstName || user?.username || 'User'}
                  </span>
                }
                id="user-nav-dropdown"
                align="end"
              >
                <NavDropdown.Item href="/app/profile">
                  <i className="bi bi-person me-2"></i>
                  My Profile
                </NavDropdown.Item>
                <NavDropdown.Item href="/app/settings">
                  <i className="bi bi-gear me-2"></i>
                  Settings
                </NavDropdown.Item>
                <NavDropdown.Item href="/app/help">
                  <i className="bi bi-question-circle me-2"></i>
                  Help & Support
                </NavDropdown.Item>
                <NavDropdown.Divider />
                <NavDropdown.Item onClick={handleLogout}>
                  <i className="bi bi-box-arrow-right me-2"></i>
                  Logout
                </NavDropdown.Item>
              </NavDropdown>
            ) : (
              <Nav.Link href="/login" className="text-white">
                <i className="bi bi-box-arrow-in-right me-2"></i>
                Login
              </Nav.Link>
            )}
          </Nav>
        </Navbar.Collapse>
      </Container>
    </Navbar>
  );
};

export default Header;
