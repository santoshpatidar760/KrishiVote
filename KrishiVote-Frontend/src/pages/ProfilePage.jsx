import React, { useState } from 'react';
import { 
  Container, 
  Row, 
  Col, 
  Card, 
  Form, 
  Button, 
  Badge, 
  Tab, 
  Tabs, 
  Alert,
  Image,
  ListGroup
} from 'react-bootstrap';
import { useSelector, useDispatch } from 'react-redux';

const ProfilePage = () => {
  const dispatch = useDispatch();
  const { user } = useSelector((state) => state.auth);
  const [activeTab, setActiveTab] = useState('profile');
  const [isEditing, setIsEditing] = useState(false);
  const [showAlert, setShowAlert] = useState(false);
  
  const [formData, setFormData] = useState({
    firstName: user?.firstName || '',
    lastName: user?.lastName || '',
    email: user?.email || '',
    username: user?.username || '',
    phone: '',
    location: '',
    bio: '',
    currentPassword: '',
    newPassword: '',
    confirmPassword: ''
  });

  const handleInputChange = (e) => {
    const { name, value } = e.target;
    setFormData(prev => ({
      ...prev,
      [name]: value
    }));
  };

  const handleSaveProfile = () => {
    // Here you would dispatch an action to update the user profile
    setIsEditing(false);
    setShowAlert(true);
    setTimeout(() => setShowAlert(false), 3000);
  };

  const handlePasswordChange = () => {
    // Here you would dispatch an action to change password
    setFormData(prev => ({
      ...prev,
      currentPassword: '',
      newPassword: '',
      confirmPassword: ''
    }));
    setShowAlert(true);
    setTimeout(() => setShowAlert(false), 3000);
  };

  const getRoleBadgeColor = (role) => {
    switch (role?.toLowerCase()) {
      case 'admin':
        return 'danger';
      case 'moderator':
        return 'warning';
      case 'farmer':
        return 'success';
      default:
        return 'secondary';
    }
  };

  return (
    <Container fluid className="py-4">
      <Row>
        <Col lg={4} className="mb-4">
          <Card className="text-center">
            <Card.Body>
              <div className="position-relative d-inline-block">
                <Image
                  src={`https://ui-avatars.com/api/?name=${user?.firstName || 'User'}&background=random&size=120`}
                  roundedCircle
                  width={120}
                  height={120}
                  className="mb-3"
                />
                <Button
                  variant="primary"
                  size="sm"
                  className="position-absolute bottom-0 end-0 rounded-circle"
                  style={{ width: '30px', height: '30px' }}
                >
                  <i className="bi bi-camera"></i>
                </Button>
              </div>
              <h4 className="mb-1">
                {user?.firstName || user?.username || 'User'}
                {user?.lastName && ` ${user.lastName}`}
              </h4>
              <p className="text-muted mb-2">@{user?.username}</p>
              <Badge bg={getRoleBadgeColor(user?.role || '')} className="mb-3">
                {user?.role || 'User'}
              </Badge>
              <div className="d-flex justify-content-center gap-2">
                <Button variant="outline-primary" size="sm">
                  <i className="bi bi-envelope me-1"></i>
                  Message
                </Button>
                <Button variant="outline-secondary" size="sm">
                  <i className="bi bi-share me-1"></i>
                  Share
                </Button>
              </div>
            </Card.Body>
          </Card>

          <Card className="mt-3">
            <Card.Header>
              <h6 className="mb-0">
                <i className="bi bi-info-circle me-2"></i>
                Quick Info
              </h6>
            </Card.Header>
            <Card.Body>
              <ListGroup variant="flush">
                <ListGroup.Item className="d-flex justify-content-between px-0">
                  <span className="text-muted">Email:</span>
                  <span>{user?.email}</span>
                </ListGroup.Item>
                <ListGroup.Item className="d-flex justify-content-between px-0">
                  <span className="text-muted">Status:</span>
                  <Badge bg={user?.isVerified ? 'success' : 'warning'}>
                    {user?.isVerified ? 'Verified' : 'Pending'}
                  </Badge>
                </ListGroup.Item>
                <ListGroup.Item className="d-flex justify-content-between px-0">
                  <span className="text-muted">Member Since:</span>
                  <span>Jan 2024</span>
                </ListGroup.Item>
              </ListGroup>
            </Card.Body>
          </Card>
        </Col>

        <Col lg={8}>
          {showAlert && (
            <Alert variant="success" dismissible onClose={() => setShowAlert(false)}>
              <i className="bi bi-check-circle me-2"></i>
              Changes saved successfully!
            </Alert>
          )}

          <Card>
            <Card.Header>
              <Tabs
                activeKey={activeTab}
                onSelect={(k) => setActiveTab(k || 'profile')}
                className="border-0"
              >
                <Tab eventKey="profile" title={
                  <span><i className="bi bi-person me-2"></i>Profile</span>
                }>
                </Tab>
                <Tab eventKey="security" title={
                  <span><i className="bi bi-shield-lock me-2"></i>Security</span>
                }>
                </Tab>
                <Tab eventKey="preferences" title={
                  <span><i className="bi bi-gear me-2"></i>Preferences</span>
                }>
                </Tab>
              </Tabs>
            </Card.Header>

            <Card.Body>
              {activeTab === 'profile' && (
                <div>
                  <div className="d-flex justify-content-between align-items-center mb-4">
                    <h5 className="mb-0">Personal Information</h5>
                    <Button
                      variant={isEditing ? "success" : "outline-primary"}
                      size="sm"
                      onClick={isEditing ? handleSaveProfile : () => setIsEditing(true)}
                    >
                      <i className={`bi ${isEditing ? 'bi-check' : 'bi-pencil'} me-1`}></i>
                      {isEditing ? 'Save Changes' : 'Edit Profile'}
                    </Button>
                  </div>

                  <Form>
                    <Row>
                      <Col md={6}>
                        <Form.Group className="mb-3">
                          <Form.Label>First Name</Form.Label>
                          <Form.Control
                            type="text"
                            name="firstName"
                            value={formData.firstName}
                            onChange={handleInputChange}
                            disabled={!isEditing}
                          />
                        </Form.Group>
                      </Col>
                      <Col md={6}>
                        <Form.Group className="mb-3">
                          <Form.Label>Last Name</Form.Label>
                          <Form.Control
                            type="text"
                            name="lastName"
                            value={formData.lastName}
                            onChange={handleInputChange}
                            disabled={!isEditing}
                          />
                        </Form.Group>
                      </Col>
                    </Row>

                    <Row>
                      <Col md={6}>
                        <Form.Group className="mb-3">
                          <Form.Label>Username</Form.Label>
                          <Form.Control
                            type="text"
                            name="username"
                            value={formData.username}
                            onChange={handleInputChange}
                            disabled={!isEditing}
                          />
                        </Form.Group>
                      </Col>
                      <Col md={6}>
                        <Form.Group className="mb-3">
                          <Form.Label>Email</Form.Label>
                          <Form.Control
                            type="email"
                            name="email"
                            value={formData.email}
                            onChange={handleInputChange}
                            disabled={!isEditing}
                          />
                        </Form.Group>
                      </Col>
                    </Row>

                    <Row>
                      <Col md={6}>
                        <Form.Group className="mb-3">
                          <Form.Label>Phone</Form.Label>
                          <Form.Control
                            type="tel"
                            name="phone"
                            value={formData.phone}
                            onChange={handleInputChange}
                            disabled={!isEditing}
                            placeholder="Enter phone number"
                          />
                        </Form.Group>
                      </Col>
                      <Col md={6}>
                        <Form.Group className="mb-3">
                          <Form.Label>Location</Form.Label>
                          <Form.Control
                            type="text"
                            name="location"
                            value={formData.location}
                            onChange={handleInputChange}
                            disabled={!isEditing}
                            placeholder="Enter location"
                          />
                        </Form.Group>
                      </Col>
                    </Row>

                    <Form.Group className="mb-3">
                      <Form.Label>Bio</Form.Label>
                      <Form.Control
                        as="textarea"
                        rows={4}
                        name="bio"
                        value={formData.bio}
                        onChange={handleInputChange}
                        disabled={!isEditing}
                        placeholder="Tell us about yourself..."
                      />
                    </Form.Group>

                    {isEditing && (
                      <div className="d-flex gap-2">
                        <Button variant="secondary" onClick={() => setIsEditing(false)}>
                          Cancel
                        </Button>
                        <Button variant="primary" onClick={handleSaveProfile}>
                          Save Changes
                        </Button>
                      </div>
                    )}
                  </Form>
                </div>
              )}

              {activeTab === 'security' && (
                <div>
                  <h5 className="mb-4">Change Password</h5>
                  <Form>
                    <Form.Group className="mb-3">
                      <Form.Label>Current Password</Form.Label>
                      <Form.Control
                        type="password"
                        name="currentPassword"
                        value={formData.currentPassword}
                        onChange={handleInputChange}
                        placeholder="Enter current password"
                      />
                    </Form.Group>

                    <Form.Group className="mb-3">
                      <Form.Label>New Password</Form.Label>
                      <Form.Control
                        type="password"
                        name="newPassword"
                        value={formData.newPassword}
                        onChange={handleInputChange}
                        placeholder="Enter new password"
                      />
                    </Form.Group>

                    <Form.Group className="mb-3">
                      <Form.Label>Confirm New Password</Form.Label>
                      <Form.Control
                        type="password"
                        name="confirmPassword"
                        value={formData.confirmPassword}
                        onChange={handleInputChange}
                        placeholder="Confirm new password"
                      />
                    </Form.Group>

                    <Button variant="primary" onClick={handlePasswordChange}>
                      Update Password
                    </Button>
                  </Form>

                  <hr className="my-4" />

                  <h5 className="mb-3">Two-Factor Authentication</h5>
                  <div className="d-flex justify-content-between align-items-center">
                    <div>
                      <p className="mb-1">Secure your account with 2FA</p>
                      <small className="text-muted">
                        Add an extra layer of security to your account
                      </small>
                    </div>
                    <Button variant="outline-primary">
                      Enable 2FA
                    </Button>
                  </div>
                </div>
              )}

              {activeTab === 'preferences' && (
                <div>
                  <h5 className="mb-4">Notification Preferences</h5>
                  <Form>
                    <Form.Check
                      type="switch"
                      id="email-notifications"
                      label="Email notifications"
                      className="mb-3"
                      defaultChecked
                    />
                    <Form.Check
                      type="switch"
                      id="push-notifications"
                      label="Push notifications"
                      className="mb-3"
                      defaultChecked
                    />
                    <Form.Check
                      type="switch"
                      id="sms-notifications"
                      label="SMS notifications"
                      className="mb-3"
                    />
                    <Form.Check
                      type="switch"
                      id="marketing-emails"
                      label="Marketing emails"
                      className="mb-3"
                    />
                  </Form>

                  <hr className="my-4" />

                  <h5 className="mb-3">Privacy Settings</h5>
                  <Form>
                    <Form.Check
                      type="switch"
                      id="profile-visibility"
                      label="Make profile public"
                      className="mb-3"
                      defaultChecked
                    />
                    <Form.Check
                      type="switch"
                      id="activity-status"
                      label="Show activity status"
                      className="mb-3"
                      defaultChecked
                    />
                    <Form.Check
                      type="switch"
                      id="contact-info"
                      label="Allow others to see contact info"
                      className="mb-3"
                    />
                  </Form>
                </div>
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
};

export default ProfilePage;
