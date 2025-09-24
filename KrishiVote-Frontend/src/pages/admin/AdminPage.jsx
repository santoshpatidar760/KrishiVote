import React, { useState } from 'react';
import { 
  Container, 
  Row, 
  Col, 
  Card, 
  Button,
  Table,
  Badge,
  Tab,
  Tabs,
  Form,
  Modal,
  Alert
} from 'react-bootstrap';

const AdminPage = () => {
  const [activeTab, setActiveTab] = useState('overview');
  const [showUserModal, setShowUserModal] = useState(false);
  const [showDeleteAlert, setShowDeleteAlert] = useState('');

  // Mock admin data
  const adminData = {
    stats: {
      totalUsers: 10250,
      activeFarmers: 8420,
      totalPolls: 245,
      moderationQueue: 12
    },
    recentUsers: [
      { id: 1, name: "Rajesh Kumar", email: "rajesh@email.com", role: "Farmer", status: "Active", joinDate: "2024-01-15" },
      { id: 2, name: "Priya Sharma", email: "priya@email.com", role: "Expert", status: "Active", joinDate: "2024-01-14" },
      { id: 3, name: "Amit Singh", email: "amit@email.com", role: "Farmer", status: "Pending", joinDate: "2024-01-13" },
      { id: 4, name: "Sunita Devi", email: "sunita@email.com", role: "Farmer", status: "Active", joinDate: "2024-01-12" }
    ],
    pendingPolls: [
      { id: 1, title: "Best Irrigation Method", author: "Vikram Patel", status: "Under Review", submitted: "2024-01-15" },
      { id: 2, title: "Organic Fertilizer Benefits", author: "Meera Singh", status: "Flagged", submitted: "2024-01-14" },
      { id: 3, title: "Crop Rotation Strategies", author: "Ravi Kumar", status: "Under Review", submitted: "2024-01-13" }
    ],
    systemHealth: {
      serverStatus: "Healthy",
      dbConnections: 85,
      apiRequests: 12450,
      errorRate: 0.2
    }
  };

  const handleDeleteUser = (userId) => {
    setShowDeleteAlert(userId);
  };

  const confirmDelete = () => {
    // Implement delete logic here
    setShowDeleteAlert('');
  };

  return (
    <Container fluid className="py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold text-danger">
          <i className="bi bi-shield-lock me-3"></i>
          Admin Panel
        </h2>
        <div className="d-flex gap-2">
          <Button variant="outline-danger">
            <i className="bi bi-download me-2"></i>
            Export Data
          </Button>
          <Button variant="danger">
            <i className="bi bi-gear me-2"></i>
            System Settings
          </Button>
        </div>
      </div>

      {/* System Status Alert */}
      <Alert variant="success" className="mb-4">
        <i className="bi bi-check-circle me-2"></i>
        System Status: {adminData.systemHealth.serverStatus} | 
        API Requests: {adminData.systemHealth.apiRequests.toLocaleString()} | 
        Error Rate: {adminData.systemHealth.errorRate}%
      </Alert>

      {/* Overview Stats */}
      <Row className="g-4 mb-4">
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center h-100">
            <Card.Body>
              <div className="bg-primary text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-people fs-4"></i>
              </div>
              <h3 className="fw-bold text-primary">{adminData.stats.totalUsers.toLocaleString()}</h3>
              <p className="text-muted mb-0">Total Users</p>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center h-100">
            <Card.Body>
              <div className="bg-success text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-person-check fs-4"></i>
              </div>
              <h3 className="fw-bold text-success">{adminData.stats.activeFarmers.toLocaleString()}</h3>
              <p className="text-muted mb-0">Active Farmers</p>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center h-100">
            <Card.Body>
              <div className="bg-info text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-clipboard-data fs-4"></i>
              </div>
              <h3 className="fw-bold text-info">{adminData.stats.totalPolls}</h3>
              <p className="text-muted mb-0">Total Polls</p>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center h-100">
            <Card.Body>
              <div className="bg-warning text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-exclamation-triangle fs-4"></i>
              </div>
              <h3 className="fw-bold text-warning">{adminData.stats.moderationQueue}</h3>
              <p className="text-muted mb-0">Pending Review</p>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {/* Admin Management Tabs */}
      <Card className="border-0 shadow-sm">
        <Card.Header className="bg-transparent border-0">
          <Tabs 
            activeKey={activeTab} 
            onSelect={(k) => setActiveTab(k || 'overview')}
            className="border-0"
          >
            <Tab eventKey="overview" title="User Management">
            </Tab>
            <Tab eventKey="moderation" title="Content Moderation">
            </Tab>
            <Tab eventKey="system" title="System Health">
            </Tab>
            <Tab eventKey="reports" title="Reports">
            </Tab>
          </Tabs>
        </Card.Header>
        <Card.Body>
          {activeTab === 'overview' && (
            <div>
              <div className="d-flex justify-content-between align-items-center mb-4">
                <h5 className="fw-bold">Recent User Registrations</h5>
                <Button variant="primary" onClick={() => setShowUserModal(true)}>
                  <i className="bi bi-person-plus me-2"></i>
                  Add User
                </Button>
              </div>
              <div className="table-responsive">
                <Table striped hover>
                  <thead className="table-dark">
                    <tr>
                      <th>Name</th>
                      <th>Email</th>
                      <th>Role</th>
                      <th>Status</th>
                      <th>Join Date</th>
                      <th>Actions</th>
                    </tr>
                  </thead>
                  <tbody>
                    {adminData.recentUsers.map((user) => (
                      <tr key={user.id}>
                        <td className="fw-bold">{user.name}</td>
                        <td>{user.email}</td>
                        <td>
                          <Badge bg={user.role === 'Expert' ? 'success' : 'primary'}>
                            {user.role}
                          </Badge>
                        </td>
                        <td>
                          <Badge bg={user.status === 'Active' ? 'success' : 'warning'}>
                            {user.status}
                          </Badge>
                        </td>
                        <td>{user.joinDate}</td>
                        <td>
                          <div className="d-flex gap-1">
                            <Button size="sm" variant="outline-primary">
                              <i className="bi bi-eye"></i>
                            </Button>
                            <Button size="sm" variant="outline-success">
                              <i className="bi bi-pencil"></i>
                            </Button>
                            <Button 
                              size="sm" 
                              variant="outline-danger"
                              onClick={() => handleDeleteUser(user.id.toString())}
                            >
                              <i className="bi bi-trash"></i>
                            </Button>
                          </div>
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </Table>
              </div>
            </div>
          )}

          {activeTab === 'moderation' && (
            <div>
              <h5 className="fw-bold mb-4">Content Moderation Queue</h5>
              {adminData.pendingPolls.map((poll) => (
                <Card key={poll.id} className="mb-3 border">
                  <Card.Body>
                    <Row className="align-items-center">
                      <Col md={6}>
                        <h6 className="fw-bold text-primary mb-1">{poll.title}</h6>
                        <p className="text-muted mb-1">By: {poll.author}</p>
                        <small className="text-muted">Submitted: {poll.submitted}</small>
                      </Col>
                      <Col md={3}>
                        <Badge bg={poll.status === 'Flagged' ? 'danger' : 'warning'}>
                          {poll.status}
                        </Badge>
                      </Col>
                      <Col md={3}>
                        <div className="d-flex gap-2">
                          <Button size="sm" variant="success">
                            <i className="bi bi-check-lg me-1"></i>
                            Approve
                          </Button>
                          <Button size="sm" variant="danger">
                            <i className="bi bi-x-lg me-1"></i>
                            Reject
                          </Button>
                        </div>
                      </Col>
                    </Row>
                  </Card.Body>
                </Card>
              ))}
            </div>
          )}

          {activeTab === 'system' && (
            <Row className="g-4">
              <Col md={6}>
                <h5 className="fw-bold mb-4">System Performance</h5>
                <Card className="border">
                  <Card.Body>
                    <div className="d-flex justify-content-between align-items-center mb-3">
                      <span className="fw-bold">Server Status</span>
                      <Badge bg="success">{adminData.systemHealth.serverStatus}</Badge>
                    </div>
                    <div className="d-flex justify-content-between align-items-center mb-3">
                      <span className="fw-bold">Database Connections</span>
                      <span className="text-primary">{adminData.systemHealth.dbConnections}/100</span>
                    </div>
                    <div className="d-flex justify-content-between align-items-center mb-3">
                      <span className="fw-bold">API Requests (24h)</span>
                      <span className="text-success">{adminData.systemHealth.apiRequests.toLocaleString()}</span>
                    </div>
                    <div className="d-flex justify-content-between align-items-center">
                      <span className="fw-bold">Error Rate</span>
                      <span className="text-success">{adminData.systemHealth.errorRate}%</span>
                    </div>
                  </Card.Body>
                </Card>
              </Col>
              <Col md={6}>
                <h5 className="fw-bold mb-4">System Actions</h5>
                <div className="d-grid gap-3">
                  <Button variant="outline-primary" size="lg">
                    <i className="bi bi-arrow-clockwise me-2"></i>
                    Restart Services
                  </Button>
                  <Button variant="outline-warning" size="lg">
                    <i className="bi bi-database me-2"></i>
                    Backup Database
                  </Button>
                  <Button variant="outline-info" size="lg">
                    <i className="bi bi-file-text me-2"></i>
                    View Logs
                  </Button>
                  <Button variant="outline-danger" size="lg">
                    <i className="bi bi-exclamation-triangle me-2"></i>
                    Maintenance Mode
                  </Button>
                </div>
              </Col>
            </Row>
          )}

          {activeTab === 'reports' && (
            <div className="text-center py-5">
              <i className="bi bi-file-earmark-bar-graph display-1 text-muted"></i>
              <h4 className="text-muted mt-3">Advanced Reporting</h4>
              <p className="text-muted">
                Detailed system reports, user analytics, and data exports will be available here.
              </p>
              <Button variant="primary">
                <i className="bi bi-download me-2"></i>
                Generate Report
              </Button>
            </div>
          )}
        </Card.Body>
      </Card>

      {/* Add User Modal */}
      <Modal show={showUserModal} onHide={() => setShowUserModal(false)} size="lg">
        <Modal.Header closeButton>
          <Modal.Title>Add New User</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Form>
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Full Name</Form.Label>
                  <Form.Control type="text" placeholder="Enter full name" />
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Email</Form.Label>
                  <Form.Control type="email" placeholder="Enter email" />
                </Form.Group>
              </Col>
            </Row>
            <Row>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Role</Form.Label>
                  <Form.Select>
                    <option value="">Select Role</option>
                    <option value="farmer">Farmer</option>
                    <option value="expert">Expert</option>
                    <option value="admin">Admin</option>
                  </Form.Select>
                </Form.Group>
              </Col>
              <Col md={6}>
                <Form.Group className="mb-3">
                  <Form.Label>Phone Number</Form.Label>
                  <Form.Control type="tel" placeholder="Enter phone number" />
                </Form.Group>
              </Col>
            </Row>
            <Form.Group className="mb-3">
              <Form.Label>Address</Form.Label>
              <Form.Control as="textarea" rows={3} placeholder="Enter address" />
            </Form.Group>
          </Form>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowUserModal(false)}>
            Cancel
          </Button>
          <Button variant="primary">
            <i className="bi bi-person-plus me-2"></i>
            Add User
          </Button>
        </Modal.Footer>
      </Modal>

      {/* Delete Confirmation Modal */}
      <Modal show={!!showDeleteAlert} onHide={() => setShowDeleteAlert('')}>
        <Modal.Header closeButton>
          <Modal.Title className="text-danger">Confirm Deletion</Modal.Title>
        </Modal.Header>
        <Modal.Body>
          <Alert variant="danger">
            <i className="bi bi-exclamation-triangle me-2"></i>
            Are you sure you want to delete this user? This action cannot be undone.
          </Alert>
        </Modal.Body>
        <Modal.Footer>
          <Button variant="secondary" onClick={() => setShowDeleteAlert('')}>
            Cancel
          </Button>
          <Button variant="danger" onClick={confirmDelete}>
            <i className="bi bi-trash me-2"></i>
            Delete User
          </Button>
        </Modal.Footer>
      </Modal>
    </Container>
  );
};

export default AdminPage;
