import React, { useState } from 'react';
import {
  Container,
  Row,
  Col,
  Card,
  Form,
  Button,
  Alert,
  Spinner,
} from 'react-bootstrap';
import { Link, useNavigate, useLocation } from 'react-router-dom';
import { useAuth } from '../../contexts/AuthContext';
import { useForm } from '../../hooks/useForm'; 
import { validationConfigs } from '../../utils/validationConfig'; 

const LoginPage = () => {
  const navigate = useNavigate();
  const location = useLocation();
  
  const { login, error, clearError, loading } = useAuth();
  const from = location.state?.from?.pathname || '/app/dashboard';
  const [showPassword, setShowPassword] = useState(false);

  const {
    values,
    errors,
    touched,
    isValid,
    handleChange,
    handleBlur,
    handleSubmit: handleFormSubmit,
    resetForm
  } = useForm(
    {
      usernameOrEmail: '',
      password: ''
    },
    validationConfigs.userLogin,
    {
      validateOnChange: true,
      validateOnBlur: true,
      onSubmit: handleLogin
    }
  );

  async function handleLogin(formData) {
    try {
      await login(formData.usernameOrEmail, formData.password);
      navigate(from, { replace: true });
    } catch (error) {
      console.error('Login failed:', error);
    }
  }

  const handleSubmit = async (e) => {
    e.preventDefault();
    const isFormValid = await handleFormSubmit(e);
    
    if (!isFormValid) {
      return;
    }
  };

  return (
    <div className="auth-page bg-light min-vh-100 d-flex align-items-center">
      <Container>
        <Row className="justify-content-center">
          <Col md={6} lg={5} xl={4}>
            <Card className="shadow-lg border-0">
              <Card.Body className="p-5">
                <div className="text-center mb-4">
                  <div className="auth-logo mb-3">
                    <i className="bi bi-diagram-3 display-3 text-primary"></i>
                  </div>
                  <h2 className="fw-bold text-primary mb-2">CropVote Pro</h2>
                  <p className="text-muted">Sign in to your account</p>
                </div>

                {error && (
                  <Alert variant="danger" dismissible onClose={clearError}>
                    <Alert.Heading>Login Failed</Alert.Heading>
                    {typeof error === 'string' ? error : 'An error occurred during login'}
                  </Alert>
                )}

                <Form onSubmit={handleSubmit}>
                  <Form.Group className="mb-3">
                    <Form.Label>Email or Username</Form.Label>
                    <Form.Control
                      name="usernameOrEmail"
                      type="text"
                      value={values.usernameOrEmail}
                      onChange={handleChange}
                      onBlur={handleBlur}
                      isInvalid={touched.usernameOrEmail && !!errors.usernameOrEmail}
                      placeholder="Enter your email or username"
                      required
                      disabled={loading}
                      autoComplete="username email"
                    />
                    <Form.Control.Feedback type="invalid">
                      {errors.usernameOrEmail}
                    </Form.Control.Feedback>
                  </Form.Group>

                  <Form.Group className="mb-4">
                    <Form.Label>Password</Form.Label>
                    <div className="input-group">
                      <Form.Control
                        name="password"
                        type={showPassword ? 'text' : 'password'}
                        value={values.password}
                        onChange={handleChange}
                        onBlur={handleBlur}
                        isInvalid={touched.password && !!errors.password}
                        placeholder="Enter your password"
                        required
                        disabled={loading}
                        autoComplete="current-password"
                      />
                      <Button
                        variant="outline-secondary"
                        onClick={() => setShowPassword(!showPassword)}
                        tabIndex={-1}
                        disabled={loading}
                        style={{ border: '1px solid #ced4da', borderLeft: 'none' }}
                      >
                        <i className={`bi ${showPassword ? 'bi-eye-slash' : 'bi-eye'}`}></i>
                      </Button>
                    </div>
                    {touched.password && errors.password && (
                      <div className="invalid-feedback d-block">
                        {errors.password}
                      </div>
                    )}
                  </Form.Group>

                  <div className="d-flex justify-content-between align-items-center mb-4">
                    <Form.Check type="checkbox" label="Remember me" disabled={loading} />
                    <Link to="/forgot-password" className="text-decoration-none">
                      Forgot password?
                    </Link>
                  </div>

                  {/* Demo Accounts Info */}
                  <div className="mb-3 p-3 bg-light rounded">
                    <h6 className="fw-bold text-muted mb-2">Demo Accounts:</h6>
                    <div className="small">
                      <div className="mb-1"><strong>Admin:</strong> admin@farmerpoll.com / admin123</div>
                      <div className="mb-1"><strong>Farmer:</strong> farmer@farmerpoll.com / farmer123</div>
                      <div><strong>User:</strong> user@farmerpoll.com / user123</div>
                    </div>
                  </div>

                  <Button
                    type="submit"
                    variant="primary"
                    size="lg"
                    className="w-100 mb-3"
                    disabled={loading || !isValid || !values.usernameOrEmail || !values.password}
                  >
                    {loading ? (
                      <>
                        <Spinner animation="border" size="sm" className="me-2" />
                        Signing in...
                      </>
                    ) : (
                      <>
                        <i className="bi bi-box-arrow-in-right me-2"></i>
                        Sign In
                      </>
                    )}
                  </Button>

                  <div className="text-center">
                    <span className="text-muted">Don't have an account? </span>
                    <Link to="/register" className="text-decoration-none fw-semibold">
                      Sign up
                    </Link>
                  </div>
                </Form>
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>
    </div>
  );
};

export default LoginPage;
