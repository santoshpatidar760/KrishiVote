// Protected Route Component for Role-based Access Control
import React from 'react';
import { Navigate, useLocation } from 'react-router-dom';
import { useAuth } from '../contexts/AuthContext';
import { Spinner, Container, Alert } from 'react-bootstrap';

const ProtectedRoute = ({
  children,
  requiredRole,
  requiredRoles,
  adminOnly = false,
  farmerOnly = false,
  redirectTo = '/login'
}) => {
  const { isAuthenticated, user, loading, hasRole } = useAuth();
  const location = useLocation();

  // Show loading spinner while checking authentication
  if (loading) {
    return (
      <Container className="d-flex justify-content-center align-items-center" style={{ minHeight: '50vh' }}>
        <div className="text-center">
          <Spinner animation="border" variant="primary" />
          <p className="mt-2 text-muted">Checking authentication...</p>
        </div>
      </Container>
    );
  }

  // Redirect to login if not authenticated
  if (!isAuthenticated) {
    return <Navigate to={redirectTo} state={{ from: location }} replace />;
  }

  // Check admin only access
  if (adminOnly && !hasRole('ADMIN')) {
    return (
      <Container className="mt-4">
        <Alert variant="danger">
          <Alert.Heading>Access Denied</Alert.Heading>
          <p>You need administrator privileges to access this page.</p>
        </Alert>
      </Container>
    );
  }

  // Check farmer only access
  if (farmerOnly && !hasRole('FARMER')) {
    return (
      <Container className="mt-4">
        <Alert variant="warning">
          <Alert.Heading>Farmer Access Required</Alert.Heading>
          <p>This page is only accessible to registered farmers.</p>
        </Alert>
      </Container>
    );
  }

  // Check specific role requirement
  if (requiredRole && !hasRole(requiredRole)) {
    return (
      <Container className="mt-4">
        <Alert variant="danger">
          <Alert.Heading>Insufficient Permissions</Alert.Heading>
          <p>You do not have the required permissions to access this page.</p>
          <p>Required role: <strong>{requiredRole}</strong></p>
        </Alert>
      </Container>
    );
  }

  // Check multiple roles requirement (user must have at least one)
  if (requiredRoles && requiredRoles.length > 0) {
    const hasAnyRequiredRole = requiredRoles.some(role => hasRole(role));
    if (!hasAnyRequiredRole) {
      return (
        <Container className="mt-4">
          <Alert variant="danger">
            <Alert.Heading>Insufficient Permissions</Alert.Heading>
            <p>You do not have the required permissions to access this page.</p>
            <p>Required roles: <strong>{requiredRoles.join(', ')}</strong></p>
          </Alert>
        </Container>
      );
    }
  }

  // User is authenticated and has required permissions
  return <>{children}</>;
};

// Specific route components for common use cases
export const AdminRoute = ({ children }) => {
  return <ProtectedRoute adminOnly>{children}</ProtectedRoute>;
};

export const FarmerRoute = ({ children }) => {
  return <ProtectedRoute farmerOnly>{children}</ProtectedRoute>;
};

export const UserRoute = ({ children }) => {
  return <ProtectedRoute requiredRoles={['USER', 'FARMER', 'ADMIN']}>{children}</ProtectedRoute>;
};

// Route that requires user to be a farmer or admin
export const FarmerOrAdminRoute = ({ children }) => {
  return <ProtectedRoute requiredRoles={['FARMER', 'ADMIN']}>{children}</ProtectedRoute>;
};

// Higher-order component for protecting components
export function withAuth(Component, options = {}) {
  return function ProtectedComponent(props) {
    return (
      <ProtectedRoute {...options}>
        <Component {...props} />
      </ProtectedRoute>
    );
  };
}

// Hook for conditional rendering based on permissions
export const usePermissions = () => {
  const { isAuthenticated, hasRole, isAdmin, isFarmer } = useAuth();

  return {
    isAuthenticated,
    hasRole,
    isAdmin: isAdmin(),
    isFarmer: isFarmer(),
    canAccess: (requiredRoles) => {
      return isAuthenticated && requiredRoles.some(role => hasRole(role));
    },
    canManagePolls: () => {
      return isAuthenticated && (hasRole('ADMIN') || hasRole('FARMER'));
    },
    canViewAnalytics: () => {
      return isAuthenticated && (hasRole('ADMIN') || hasRole('FARMER'));
    },
    canManageUsers: () => {
      return isAuthenticated && hasRole('ADMIN');
    },
    canManageFarmers: () => {
      return isAuthenticated && hasRole('ADMIN');
    },
    canManageCrops: () => {
      return isAuthenticated && hasRole('ADMIN');
    }
  };
};

export default ProtectedRoute;
