import React, { useState } from 'react';
import { 
  Container, 
  Row, 
  Col, 
  Card, 
  Button,
  ProgressBar,
  Tab,
  Tabs,
  Form,
  Badge
} from 'react-bootstrap';

const AnalyticsPage = () => {
  const [activeTab, setActiveTab] = useState('overview');
  const [dateRange, setDateRange] = useState('30days');

  // Mock analytics data
  const analyticsData = {
    overview: {
      totalPolls: 245,
      activePolls: 23,
      totalVotes: 15420,
      participation: 78,
      growth: 12.5
    },
    polls: [
      {
        id: 1,
        title: "Best Fertilizer for Wheat",
        votes: 1420,
        participation: 85,
        status: "Active",
        category: "Crop Management"
      },
      {
        id: 2,
        title: "Organic vs Chemical Pesticides",
        votes: 980,
        participation: 67,
        status: "Closed",
        category: "Pest Control"
      },
      {
        id: 3,
        title: "Water Conservation Techniques",
        votes: 1150,
        participation: 72,
        status: "Active",
        category: "Water Management"
      }
    ],
    demographics: {
      states: [
        { name: "Punjab", farmers: 2840, percentage: 28 },
        { name: "Maharashtra", farmers: 2340, percentage: 23 },
        { name: "Gujarat", farmers: 1950, percentage: 19 },
        { name: "Rajasthan", farmers: 1680, percentage: 17 },
        { name: "Others", farmers: 1390, percentage: 13 }
      ],
      farmSizes: [
        { range: "< 2 acres", count: 3420, percentage: 34 },
        { range: "2-5 acres", count: 4180, percentage: 42 },
        { range: "5-10 acres", count: 1890, percentage: 19 },
        { range: "> 10 acres", count: 510, percentage: 5 }
      ],
      crops: [
        { name: "Wheat", farmers: 4580, percentage: 45 },
        { name: "Rice", farmers: 3780, percentage: 38 },
        { name: "Cotton", farmers: 2890, percentage: 29 },
        { name: "Sugarcane", farmers: 1950, percentage: 19 }
      ]
    },
    engagement: {
      monthlyActive: 8450,
      weeklyActive: 6720,
      dailyActive: 2180,
      avgSessionTime: "12m 34s",
      pollsPerUser: 3.2,
      commentsPerPoll: 15.7
    }
  };

  return (
    <Container fluid className="py-4">
      <div className="d-flex justify-content-between align-items-center mb-4">
        <h2 className="fw-bold text-primary">
          <i className="bi bi-graph-up me-3"></i>
          Analytics Dashboard
        </h2>
        <div className="d-flex gap-2">
          <Form.Select value={dateRange} onChange={(e) => setDateRange(e.target.value)} style={{width: 'auto'}}>
            <option value="7days">Last 7 days</option>
            <option value="30days">Last 30 days</option>
            <option value="90days">Last 90 days</option>
            <option value="1year">Last year</option>
          </Form.Select>
          <Button variant="outline-primary">
            <i className="bi bi-download me-2"></i>
            Export Report
          </Button>
        </div>
      </div>

      {/* Overview Cards */}
      <Row className="g-4 mb-4">
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center h-100">
            <Card.Body>
              <div className="bg-primary text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-clipboard-data fs-4"></i>
              </div>
              <h3 className="fw-bold text-primary">{analyticsData.overview.totalPolls}</h3>
              <p className="text-muted mb-2">Total Polls</p>
              <small className="text-success">
                <i className="bi bi-arrow-up me-1"></i>
                +{analyticsData.overview.growth}% this month
              </small>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center h-100">
            <Card.Body>
              <div className="bg-success text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-bar-chart-line fs-4"></i>
              </div>
              <h3 className="fw-bold text-success">{analyticsData.overview.activePolls}</h3>
              <p className="text-muted mb-2">Active Polls</p>
              <small className="text-success">
                <i className="bi bi-arrow-up me-1"></i>
                +8% this week
              </small>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center h-100">
            <Card.Body>
              <div className="bg-warning text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-people fs-4"></i>
              </div>
              <h3 className="fw-bold text-warning">{analyticsData.overview.totalVotes.toLocaleString()}</h3>
              <p className="text-muted mb-2">Total Votes</p>
              <small className="text-success">
                <i className="bi bi-arrow-up me-1"></i>
                +156 today
              </small>
            </Card.Body>
          </Card>
        </Col>
        <Col lg={3} md={6}>
          <Card className="border-0 shadow-sm text-center h-100">
            <Card.Body>
              <div className="bg-info text-white rounded-circle mx-auto mb-3 d-flex align-items-center justify-content-center" 
                   style={{width: '60px', height: '60px'}}>
                <i className="bi bi-graph-up-arrow fs-4"></i>
              </div>
              <h3 className="fw-bold text-info">{analyticsData.overview.participation}%</h3>
              <p className="text-muted mb-2">Participation Rate</p>
              <small className="text-success">
                <i className="bi bi-arrow-up me-1"></i>
                +5% improvement
              </small>
            </Card.Body>
          </Card>
        </Col>
      </Row>

      {/* Detailed Analytics Tabs */}
      <Card className="border-0 shadow-sm">
        <Card.Header className="bg-transparent border-0">
          <Tabs 
            activeKey={activeTab} 
            onSelect={(k) => setActiveTab(k || 'overview')}
            className="border-0"
          >
            <Tab eventKey="overview" title="Poll Performance">
            </Tab>
            <Tab eventKey="demographics" title="Demographics">
            </Tab>
            <Tab eventKey="engagement" title="User Engagement">
            </Tab>
            <Tab eventKey="trends" title="Trends">
            </Tab>
          </Tabs>
        </Card.Header>
        <Card.Body>
          {activeTab === 'overview' && (
            <Row className="g-4">
              <Col md={12}>
                <h5 className="fw-bold mb-4">Top Performing Polls</h5>
                {analyticsData.polls.map((poll) => (
                  <Card key={poll.id} className="mb-3 border">
                    <Card.Body>
                      <Row className="align-items-center">
                        <Col md={6}>
                          <h6 className="fw-bold text-primary mb-1">{poll.title}</h6>
                          <div className="d-flex gap-2 mb-2">
                            <Badge bg="info">{poll.category}</Badge>
                            <Badge bg={poll.status === 'Active' ? 'success' : 'secondary'}>
                              {poll.status}
                            </Badge>
                          </div>
                        </Col>
                        <Col md={3}>
                          <div className="text-center">
                            <h5 className="fw-bold text-primary mb-1">{poll.votes}</h5>
                            <small className="text-muted">Total Votes</small>
                          </div>
                        </Col>
                        <Col md={3}>
                          <div>
                            <div className="d-flex justify-content-between mb-1">
                              <small>Participation</small>
                              <small className="fw-bold">{poll.participation}%</small>
                            </div>
                            <ProgressBar now={poll.participation} variant="primary" />
                          </div>
                        </Col>
                      </Row>
                    </Card.Body>
                  </Card>
                ))}
              </Col>
            </Row>
          )}

          {activeTab === 'demographics' && (
            <Row className="g-4">
              <Col md={6}>
                <h5 className="fw-bold mb-4">Distribution by States</h5>
                {analyticsData.demographics.states.map((state) => (
                  <div key={state.name} className="mb-3">
                    <div className="d-flex justify-content-between mb-1">
                      <span className="fw-bold">{state.name}</span>
                      <span className="text-muted">
                        {state.farmers} farmers ({state.percentage}%)
                      </span>
                    </div>
                    <ProgressBar now={state.percentage} variant="primary" />
                  </div>
                ))}
              </Col>
              <Col md={6}>
                <h5 className="fw-bold mb-4">Farm Size Distribution</h5>
                {analyticsData.demographics.farmSizes.map((size) => (
                  <div key={size.range} className="mb-3">
                    <div className="d-flex justify-content-between mb-1">
                      <span className="fw-bold">{size.range}</span>
                      <span className="text-muted">
                        {size.count} farmers ({size.percentage}%)
                      </span>
                    </div>
                    <ProgressBar now={size.percentage} variant="success" />
                  </div>
                ))}
              </Col>
              <Col md={12}>
                <h5 className="fw-bold mb-4">Popular Crops</h5>
                <Row>
                  {analyticsData.demographics.crops.map((crop) => (
                    <Col key={crop.name} md={3} className="mb-3">
                      <Card className="text-center border">
                        <Card.Body>
                          <i className="bi bi-diagram-3 fs-2 text-success mb-2"></i>
                          <h5 className="fw-bold">{crop.name}</h5>
                          <p className="text-muted mb-1">{crop.farmers} farmers</p>
                          <Badge bg="success">{crop.percentage}%</Badge>
                        </Card.Body>
                      </Card>
                    </Col>
                  ))}
                </Row>
              </Col>
            </Row>
          )}

          {activeTab === 'engagement' && (
            <Row className="g-4">
              <Col md={6}>
                <h5 className="fw-bold mb-4">User Activity</h5>
                <Row className="g-3">
                  <Col sm={6}>
                    <Card className="text-center border">
                      <Card.Body>
                        <i className="bi bi-calendar-month fs-2 text-primary mb-2"></i>
                        <h4 className="fw-bold text-primary">{analyticsData.engagement.monthlyActive.toLocaleString()}</h4>
                        <p className="text-muted mb-0">Monthly Active Users</p>
                      </Card.Body>
                    </Card>
                  </Col>
                  <Col sm={6}>
                    <Card className="text-center border">
                      <Card.Body>
                        <i className="bi bi-calendar-week fs-2 text-success mb-2"></i>
                        <h4 className="fw-bold text-success">{analyticsData.engagement.weeklyActive.toLocaleString()}</h4>
                        <p className="text-muted mb-0">Weekly Active Users</p>
                      </Card.Body>
                    </Card>
                  </Col>
                  <Col sm={6}>
                    <Card className="text-center border">
                      <Card.Body>
                        <i className="bi bi-calendar-day fs-2 text-warning mb-2"></i>
                        <h4 className="fw-bold text-warning">{analyticsData.engagement.dailyActive.toLocaleString()}</h4>
                        <p className="text-muted mb-0">Daily Active Users</p>
                      </Card.Body>
                    </Card>
                  </Col>
                  <Col sm={6}>
                    <Card className="text-center border">
                      <Card.Body>
                        <i className="bi bi-clock fs-2 text-info mb-2"></i>
                        <h4 className="fw-bold text-info">{analyticsData.engagement.avgSessionTime}</h4>
                        <p className="text-muted mb-0">Avg Session Time</p>
                      </Card.Body>
                    </Card>
                  </Col>
                </Row>
              </Col>
              <Col md={6}>
                <h5 className="fw-bold mb-4">Engagement Metrics</h5>
                <div className="mb-4">
                  <div className="d-flex justify-content-between mb-2">
                    <span className="fw-bold">Polls per User</span>
                    <span className="text-primary fw-bold">{analyticsData.engagement.pollsPerUser}</span>
                  </div>
                  <ProgressBar now={65} variant="primary" />
                </div>
                <div className="mb-4">
                  <div className="d-flex justify-content-between mb-2">
                    <span className="fw-bold">Comments per Poll</span>
                    <span className="text-success fw-bold">{analyticsData.engagement.commentsPerPoll}</span>
                  </div>
                  <ProgressBar now={78} variant="success" />
                </div>
                <div className="mb-4">
                  <div className="d-flex justify-content-between mb-2">
                    <span className="fw-bold">User Retention Rate</span>
                    <span className="text-warning fw-bold">82%</span>
                  </div>
                  <ProgressBar now={82} variant="warning" />
                </div>
              </Col>
            </Row>
          )}

          {activeTab === 'trends' && (
            <Row className="g-4">
              <Col md={12}>
                <div className="text-center py-5">
                  <i className="bi bi-graph-up display-1 text-muted"></i>
                  <h4 className="text-muted mt-3">Trends Analysis</h4>
                  <p className="text-muted">
                    Advanced trend analysis charts and insights will be displayed here.
                    This includes growth patterns, seasonal trends, and predictive analytics.
                  </p>
                  <Button variant="primary">
                    <i className="bi bi-gear me-2"></i>
                    Configure Trends
                  </Button>
                </div>
              </Col>
            </Row>
          )}
        </Card.Body>
      </Card>
    </Container>
  );
};

export default AnalyticsPage;
