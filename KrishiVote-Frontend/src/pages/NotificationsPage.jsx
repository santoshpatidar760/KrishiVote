import React, { useEffect } from 'react';
import { Container, Row, Col, Card, Button, Badge, ListGroup, Dropdown } from 'react-bootstrap';
import { useSelector, useDispatch } from 'react-redux';
import { 
  markAsRead, 
  markAllAsRead, 
  removeNotification, 
  clearAllNotifications 
} from '../store/slices/notificationSlice';

const NotificationsPage = () => {
  const dispatch = useDispatch();
  const { notifications, unreadCount, loading } = useSelector((state) => state.notification);

  const handleMarkAsRead = (notificationId) => {
    dispatch(markAsRead(notificationId));
  };

  const handleMarkAllAsRead = () => {
    dispatch(markAllAsRead());
  };

  const handleRemoveNotification = (notificationId) => {
    dispatch(removeNotification(notificationId));
  };

  const handleClearAll = () => {
    dispatch(clearAllNotifications());
  };

  const getNotificationIcon = (type) => {
    switch (type) {
      case 'success':
        return 'bi-check-circle-fill text-success';
      case 'error':
        return 'bi-x-circle-fill text-danger';
      case 'warning':
        return 'bi-exclamation-triangle-fill text-warning';
      default:
        return 'bi-info-circle-fill text-info';
    }
  };

  const formatTimestamp = (timestamp) => {
    const now = new Date();
    const timestampDate = typeof timestamp === 'string' ? new Date(timestamp) : timestamp;
    const diff = now.getTime() - timestampDate.getTime();
    const minutes = Math.floor(diff / 60000);
    const hours = Math.floor(diff / 3600000);
    const days = Math.floor(diff / 86400000);

    if (minutes < 1) return 'Just now';
    if (minutes < 60) return `${minutes}m ago`;
    if (hours < 24) return `${hours}h ago`;
    return `${days}d ago`;
  };

  return (
    <Container fluid className="py-4">
      <Row>
        <Col>
          <div className="d-flex justify-content-between align-items-center mb-4">
            <div>
              <h2 className="mb-1">
                <i className="bi bi-bell me-2"></i>
                Notifications
              </h2>
              <p className="text-muted mb-0">
                You have {unreadCount} unread notification{unreadCount !== 1 ? 's' : ''}
              </p>
            </div>
            <div>
              <Dropdown>
                <Dropdown.Toggle variant="outline-secondary" size="sm">
                  <i className="bi bi-three-dots-vertical"></i>
                </Dropdown.Toggle>
                <Dropdown.Menu>
                  <Dropdown.Item onClick={handleMarkAllAsRead} disabled={unreadCount === 0}>
                    <i className="bi bi-check-all me-2"></i>
                    Mark all as read
                  </Dropdown.Item>
                  <Dropdown.Item onClick={handleClearAll} disabled={notifications.length === 0}>
                    <i className="bi bi-trash me-2"></i>
                    Clear all
                  </Dropdown.Item>
                </Dropdown.Menu>
              </Dropdown>
            </div>
          </div>

          <Card>
            <Card.Header className="bg-light">
              <div className="d-flex justify-content-between align-items-center">
                <h5 className="mb-0">All Notifications</h5>
                <Badge bg="primary" pill>
                  {notifications.length}
                </Badge>
              </div>
            </Card.Header>
            <Card.Body className="p-0">
              {loading ? (
                <div className="text-center py-5">
                  <div className="spinner-border" role="status">
                    <span className="visually-hidden">Loading...</span>
                  </div>
                </div>
              ) : notifications.length === 0 ? (
                <div className="text-center py-5">
                  <i className="bi bi-bell-slash display-1 text-muted"></i>
                  <h4 className="mt-3 text-muted">No notifications</h4>
                  <p className="text-muted">You're all caught up!</p>
                </div>
              ) : (
                <ListGroup variant="flush">
                  {notifications.map((notification) => (
                    <ListGroup.Item
                      key={notification.id}
                      className={`${!notification.read ? 'notification-unread' : ''} border-0`}
                      style={{ borderLeft: !notification.read ? '4px solid var(--bs-primary)' : 'none' }}
                    >
                      <div className="d-flex justify-content-between align-items-start">
                        <div className="d-flex align-items-start flex-grow-1">
                          <div className="me-3 mt-1">
                            <i className={`${getNotificationIcon(notification.type)} fs-5`}></i>
                          </div>
                          <div className="flex-grow-1">
                            <div className="d-flex justify-content-between align-items-start">
                              <div>
                                <h6 className="mb-1 fw-semibold">
                                  {notification.title}
                                  {!notification.read && (
                                    <Badge bg="primary" className="ms-2" style={{ fontSize: '0.6rem' }}>
                                      New
                                    </Badge>
                                  )}
                                </h6>
                                <p className="mb-2 text-muted">{notification.message}</p>
                                <small className="text-muted">
                                  <i className="bi bi-clock me-1"></i>
                                  {formatTimestamp(notification.timestamp)}
                                </small>
                              </div>
                            </div>
                            {notification.actionUrl && (
                              <div className="mt-2">
                                <Button variant="outline-primary" size="sm">
                                  <i className="bi bi-arrow-right me-1"></i>
                                  View Details
                                </Button>
                              </div>
                            )}
                          </div>
                        </div>
                        <Dropdown>
                          <Dropdown.Toggle 
                            variant="light" 
                            size="sm" 
                            className="border-0 shadow-none"
                            id={`dropdown-${notification.id}`}
                          >
                            <i className="bi bi-three-dots"></i>
                          </Dropdown.Toggle>
                          <Dropdown.Menu>
                            {!notification.read && (
                              <Dropdown.Item onClick={() => handleMarkAsRead(notification.id)}>
                                <i className="bi bi-check me-2"></i>
                                Mark as read
                              </Dropdown.Item>
                            )}
                            <Dropdown.Item 
                              onClick={() => handleRemoveNotification(notification.id)}
                              className="text-danger"
                            >
                              <i className="bi bi-trash me-2"></i>
                              Remove
                            </Dropdown.Item>
                          </Dropdown.Menu>
                        </Dropdown>
                      </div>
                    </ListGroup.Item>
                  ))}
                </ListGroup>
              )}
            </Card.Body>
          </Card>
        </Col>
      </Row>
    </Container>
  );
};

export default NotificationsPage;
