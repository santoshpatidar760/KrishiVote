import React from 'react';
import { Nav } from 'react-bootstrap';
import { useNavigate, useLocation } from 'react-router-dom';
import { useSelector } from 'react-redux';

const Sidebar = () => {
  const navigate = useNavigate();
  const location = useLocation();
  const { user } = useSelector((state) => state.auth);
  const isAdmin = user?.role === 'ADMIN';

  const menuItems = [
    {
      title: 'Dashboard',
      icon: 'bi-speedometer2',
      path: '/app/dashboard',
      roles: ['ADMIN', 'FARMER', 'MODERATOR']
    },
    {
      title: 'Polls & Voting',
      icon: 'bi-bar-chart-fill',
      path: '/app/polls',
      roles: ['ADMIN', 'FARMER', 'MODERATOR']
    },
    {
      title: 'Crop Management',
      icon: 'bi-flower2',
      path: '/app/crops',
      roles: ['ADMIN', 'FARMER', 'MODERATOR']
    },
    {
      title: 'Farmers Directory',
      icon: 'bi-people-fill',
      path: '/app/farmers',
      roles: ['ADMIN', 'MODERATOR']
    },
    {
      title: 'Analytics & Reports',
      icon: 'bi-graph-up-arrow',
      path: '/app/analytics',
      roles: ['ADMIN', 'FARMER', 'MODERATOR']
    },
    {
      title: 'Notifications',
      icon: 'bi-bell-fill',
      path: '/app/notifications',
      roles: ['ADMIN', 'FARMER', 'MODERATOR']
    },
    {
      title: 'Weather Forecast',
      icon: 'bi-cloud-sun-fill',
      path: '/app/weather',
      roles: ['ADMIN', 'FARMER', 'MODERATOR']
    },
    {
      title: 'Market Prices',
      icon: 'bi-currency-rupee',
      path: '/app/market',
      roles: ['ADMIN', 'FARMER', 'MODERATOR']
    }
  ];

  const adminMenuItems = [
    {
      title: 'Admin Panel',
      icon: 'bi-shield-fill-check',
      path: '/app/admin',
      roles: ['ADMIN']
    },
    {
      title: 'User Management',
      icon: 'bi-person-gear',
      path: '/app/admin/users',
      roles: ['ADMIN']
    },
    {
      title: 'System Settings',
      icon: 'bi-gear-fill',
      path: '/app/admin/settings',
      roles: ['ADMIN']
    }
  ];

  const hasRole = (requiredRoles) => {
    return user && requiredRoles.includes(user.role);
  };

  const handleNavigation = (path) => {
    navigate(path);
  };

  return (
    <div className="sidebar-custom h-100 p-3" style={{ marginTop: '70px' }}>
      {/* User Profile Section */}
      <div className="text-center mb-4 p-3 bg-light rounded">
        <div className="mb-2">
          <i className="bi bi-person-circle text-muted" style={{ fontSize: '3rem' }}></i>
        </div>
        <h6 className="mb-1">{user?.firstName || 'User'}</h6>
        <small className="text-muted text-capitalize">{user?.role?.toLowerCase() || 'Farmer'}</small>
      </div>

      {/* Main Navigation */}
      <Nav className="flex-column">
        <div className="mb-3">
          <small className="text-muted text-uppercase fw-bold px-3">Main Menu</small>
        </div>
        
        {menuItems.map((item, index) => (
          hasRole(item.roles) && (
            <Nav.Link 
              key={index}
              className={`nav-link-custom ${location.pathname === item.path ? 'active' : ''}`}
              onClick={() => handleNavigation(item.path)}
              style={{ cursor: 'pointer' }}
            >
              <i className={`bi ${item.icon}`}></i>
              {item.title}
            </Nav.Link>
          )
        ))}

        {/* Admin Section */}
        {isAdmin && (
          <>
            <hr className="my-3" />
            <div className="mb-3">
              <small className="text-muted text-uppercase fw-bold px-3">Administration</small>
            </div>
            
            {adminMenuItems.map((item, index) => (
              <Nav.Link 
                key={index}
                className={`nav-link-custom ${location.pathname === item.path ? 'active' : ''}`}
                onClick={() => handleNavigation(item.path)}
                style={{ cursor: 'pointer' }}
              >
                <i className={`bi ${item.icon}`}></i>
                {item.title}
              </Nav.Link>
            ))}
          </>
        )}

        {/* Quick Actions */}
        <hr className="my-3" />
        <div className="mb-3">
          <small className="text-muted text-uppercase fw-bold px-3">Quick Actions</small>
        </div>
        
        <Nav.Link 
          className="nav-link-custom text-primary"
          onClick={() => handleNavigation('/app/polls/create')}
          style={{ cursor: 'pointer' }}
        >
          <i className="bi bi-plus-circle"></i>
          Create Poll
        </Nav.Link>
        
        <Nav.Link 
          className="nav-link-custom text-success"
          onClick={() => handleNavigation('/app/crops/add')}
          style={{ cursor: 'pointer' }}
        >
          <i className="bi bi-plus-circle"></i>
          Add Crop
        </Nav.Link>

        {/* Help & Support */}
        <hr className="my-3" />
        <Nav.Link 
          className="nav-link-custom"
          onClick={() => handleNavigation('/app/help')}
          style={{ cursor: 'pointer' }}
        >
          <i className="bi bi-question-circle"></i>
          Help & Support
        </Nav.Link>
        
        <Nav.Link 
          className="nav-link-custom"
          onClick={() => handleNavigation('/app/feedback')}
          style={{ cursor: 'pointer' }}
        >
          <i className="bi bi-chat-heart"></i>
          Send Feedback
        </Nav.Link>
      </Nav>
    </div>
  );
};

export default Sidebar;
