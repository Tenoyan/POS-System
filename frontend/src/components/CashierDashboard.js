import React, { useState, useEffect } from 'react';
import { Container, Navbar, Table, Button, Modal, Form, Alert, Badge, Row, Col, Card, Nav } from 'react-bootstrap';
import { useNavigate } from 'react-router-dom';
import { useAuth } from '../context/AuthContext';
import api from '../services/api';

function CashierDashboard() {
  const { user, logout } = useAuth();
  const navigate = useNavigate();
  const [products, setProducts] = useState([]);
  const [cart, setCart] = useState([]);
  const [showCustomerModal, setShowCustomerModal] = useState(false);
  const [showPaymentModal, setShowPaymentModal] = useState(false);
  const [customer, setCustomer] = useState(null);
  const [customerForm, setCustomerForm] = useState({
    firstName: '',
    lastName: '',
    email: '',
    phone: '',
    address: ''
  });
  const [paymentMethod, setPaymentMethod] = useState('CASH');
  const [billEmail, setBillEmail] = useState('');
  const [billPhone, setBillPhone] = useState('');
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    fetchProducts();
  }, []);

  const fetchProducts = async () => {
    try {
      const response = await api.get('/cashier/products');
      setProducts(response.data);
    } catch (error) {
      console.error('Error fetching products:', error);
    }
  };

  const handleAddToCart = (product) => {
    if (product.stockQuantity <= 0) {
      alert('Product out of stock');
      return;
    }

    const existingItem = cart.find(item => item.product.id === product.id);
    if (existingItem) {
      if (existingItem.quantity >= product.stockQuantity) {
        alert('Cannot add more. Stock limit reached.');
        return;
      }
      setCart(cart.map(item =>
        item.product.id === product.id
          ? { ...item, quantity: item.quantity + 1 }
          : item
      ));
    } else {
      setCart([...cart, { product, quantity: 1 }]);
    }
  };

  const handleRemoveFromCart = (productId) => {
    setCart(cart.filter(item => item.product.id !== productId));
  };

  const handleUpdateQuantity = (productId, newQuantity) => {
    if (newQuantity <= 0) {
      handleRemoveFromCart(productId);
      return;
    }
    const cartItem = cart.find(item => item.product.id === productId);
    if (cartItem && newQuantity > cartItem.product.stockQuantity) {
      alert('Quantity exceeds available stock');
      return;
    }
    setCart(cart.map(item =>
      item.product.id === productId
        ? { ...item, quantity: newQuantity }
        : item
    ));
  };

  const calculateTotal = () => {
    return cart.reduce((total, item) => {
      return total + (parseFloat(item.product.price) * item.quantity);
    }, 0);
  };

  const handleCheckout = () => {
    if (cart.length === 0) {
      alert('Cart is empty');
      return;
    }
    setShowCustomerModal(true);
  };

  const handleCustomerSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);
    
    try {
      let customerData = null;
      if (customerForm.firstName || customerForm.phone) {
        const response = await api.post('/cashier/customers', customerForm);
        customerData = response.data;
        setCustomer(customerData);
      }
      setShowCustomerModal(false);
      setShowPaymentModal(true);
    } catch (error) {
      alert('Error saving customer: ' + (error.response?.data?.message || error.message));
    } finally {
      setLoading(false);
    }
  };

  const handlePaymentSubmit = async (e) => {
    e.preventDefault();
    setLoading(true);

    try {
      const transactionData = {
        transaction: {
          customer: customer ? { id: customer.id } : null,
          paymentMethod: paymentMethod,
          status: 'COMPLETED'
        },
        items: cart.map(item => ({
          product: { id: item.product.id },
          quantity: item.quantity,
          unitPrice: item.product.price,
          subtotal: parseFloat(item.product.price) * item.quantity
        })),
        email: billEmail || customerForm.email || null,
        phone: billPhone || customerForm.phone || null
      };

      await api.post('/cashier/transactions', transactionData);
      
      let successMessage = 'Transaction completed successfully!';
      if (billEmail || customerForm.email) {
        successMessage += '\nBill sent to email: ' + (billEmail || customerForm.email);
      }
      if (billPhone || customerForm.phone) {
        successMessage += '\nBill sent to phone: ' + (billPhone || customerForm.phone);
      }
      alert(successMessage);
      setCart([]);
      setCustomer(null);
      setCustomerForm({
        firstName: '',
        lastName: '',
        email: '',
        phone: '',
        address: ''
      });
      setBillEmail('');
      setBillPhone('');
      setShowPaymentModal(false);
      fetchProducts();
    } catch (error) {
      alert('Error processing transaction: ' + (error.response?.data?.message || error.message));
    } finally {
      setLoading(false);
    }
  };

  const handleLogout = () => {
    logout();
    navigate('/login');
  };

  return (
    <>
      <Navbar bg="dark" variant="dark" expand="lg">
        <Container>
          <Navbar.Brand>POS System - Cashier</Navbar.Brand>
          <Navbar.Toggle aria-controls="basic-navbar-nav" />
          <Navbar.Collapse id="basic-navbar-nav">
            <Navbar.Text className="ms-auto me-3">
              Welcome, {user?.username}
            </Navbar.Text>
            <Button variant="outline-light" onClick={handleLogout}>Logout</Button>
          </Navbar.Collapse>
        </Container>
      </Navbar>

      <Container className="mt-4">
        <Row>
          <Col md={8}>
            <Card>
              <Card.Header>
                <h4>Products</h4>
              </Card.Header>
              <Card.Body>
                <div className="table-responsive" style={{ maxHeight: '500px', overflowY: 'auto' }}>
                  <Table striped bordered hover size="sm">
                    <thead>
                      <tr>
                        <th>Name</th>
                        <th>Price</th>
                        <th>Stock</th>
                        <th>Category</th>
                        <th>Action</th>
                      </tr>
                    </thead>
                    <tbody>
                      {products.map((product) => (
                        <tr key={product.id}>
                          <td>{product.name}</td>
                          <td>${product.price}</td>
                          <td>
                            <Badge bg={product.stockQuantity > 0 ? 'success' : 'danger'}>
                              {product.stockQuantity}
                            </Badge>
                          </td>
                          <td>{product.category}</td>
                          <td>
                            <Button
                              variant="primary"
                              size="sm"
                              onClick={() => handleAddToCart(product)}
                              disabled={product.stockQuantity <= 0}
                            >
                              Add
                            </Button>
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </Table>
                </div>
              </Card.Body>
            </Card>
          </Col>

          <Col md={4}>
            <Card>
              <Card.Header>
                <h4>Cart</h4>
              </Card.Header>
              <Card.Body>
                {cart.length === 0 ? (
                  <p className="text-muted">Cart is empty</p>
                ) : (
                  <>
                    <div className="table-responsive" style={{ maxHeight: '300px', overflowY: 'auto' }}>
                      <Table size="sm">
                        <thead>
                          <tr>
                            <th>Item</th>
                            <th>Qty</th>
                            <th>Price</th>
                            <th>Total</th>
                          </tr>
                        </thead>
                        <tbody>
                          {cart.map((item) => (
                            <tr key={item.product.id}>
                              <td>{item.product.name}</td>
                              <td>
                                <div className="d-flex align-items-center">
                                  <Button
                                    variant="outline-secondary"
                                    size="sm"
                                    onClick={() => handleUpdateQuantity(item.product.id, item.quantity - 1)}
                                  >
                                    -
                                  </Button>
                                  <span className="mx-2">{item.quantity}</span>
                                  <Button
                                    variant="outline-secondary"
                                    size="sm"
                                    onClick={() => handleUpdateQuantity(item.product.id, item.quantity + 1)}
                                  >
                                    +
                                  </Button>
                                </div>
                              </td>
                              <td>${item.product.price}</td>
                              <td>${(parseFloat(item.product.price) * item.quantity).toFixed(2)}</td>
                              <td>
                                <Button
                                  variant="danger"
                                  size="sm"
                                  onClick={() => handleRemoveFromCart(item.product.id)}
                                >
                                  ×
                                </Button>
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </Table>
                    </div>
                    <hr />
                    <div className="d-flex justify-content-between">
                      <strong>Total:</strong>
                      <strong>${calculateTotal().toFixed(2)}</strong>
                    </div>
                    <Button
                      variant="success"
                      className="w-100 mt-3"
                      onClick={handleCheckout}
                    >
                      Checkout
                    </Button>
                  </>
                )}
              </Card.Body>
            </Card>
          </Col>
        </Row>
      </Container>

      {/* Customer Modal */}
      <Modal show={showCustomerModal} onHide={() => setShowCustomerModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>Customer Details (Optional)</Modal.Title>
        </Modal.Header>
        <Form onSubmit={handleCustomerSubmit}>
          <Modal.Body>
            <Form.Group className="mb-3">
              <Form.Label>First Name</Form.Label>
              <Form.Control
                type="text"
                value={customerForm.firstName}
                onChange={(e) => setCustomerForm({ ...customerForm, firstName: e.target.value })}
              />
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Last Name</Form.Label>
              <Form.Control
                type="text"
                value={customerForm.lastName}
                onChange={(e) => setCustomerForm({ ...customerForm, lastName: e.target.value })}
              />
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Email</Form.Label>
              <Form.Control
                type="email"
                value={customerForm.email}
                onChange={(e) => setCustomerForm({ ...customerForm, email: e.target.value })}
              />
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Phone</Form.Label>
              <Form.Control
                type="text"
                value={customerForm.phone}
                onChange={(e) => setCustomerForm({ ...customerForm, phone: e.target.value })}
              />
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Address</Form.Label>
              <Form.Control
                as="textarea"
                rows={2}
                value={customerForm.address}
                onChange={(e) => setCustomerForm({ ...customerForm, address: e.target.value })}
              />
            </Form.Group>
          </Modal.Body>
          <Modal.Footer>
            <Button variant="secondary" onClick={() => setShowCustomerModal(false)}>
              Skip
            </Button>
            <Button variant="primary" type="submit" disabled={loading}>
              {loading ? 'Saving...' : 'Continue'}
            </Button>
          </Modal.Footer>
        </Form>
      </Modal>

      {/* Payment Modal */}
      <Modal show={showPaymentModal} onHide={() => setShowPaymentModal(false)}>
        <Modal.Header closeButton>
          <Modal.Title>Payment</Modal.Title>
        </Modal.Header>
        <Form onSubmit={handlePaymentSubmit}>
          <Modal.Body>
            <div className="mb-3">
              <strong>Total Amount: ${calculateTotal().toFixed(2)}</strong>
            </div>

            <Form.Group className="mb-3">
              <Form.Label>Payment Method</Form.Label>
              <Form.Select
                value={paymentMethod}
                onChange={(e) => setPaymentMethod(e.target.value)}
              >
                <option value="CASH">Cash</option>
                <option value="CARD">Card</option>
                <option value="MOBILE_PAYMENT">Mobile Payment</option>
              </Form.Select>
            </Form.Group>

            <hr />
            <h6>Send Bill To (Optional)</h6>
            <Form.Group className="mb-3">
              <Form.Label>Email Address</Form.Label>
              <Form.Control
                type="email"
                placeholder="Enter email to receive bill"
                value={billEmail}
                onChange={(e) => setBillEmail(e.target.value)}
              />
              {customerForm.email && (
                <Form.Text className="text-muted">
                  Customer email: {customerForm.email}
                </Form.Text>
              )}
            </Form.Group>

            <Form.Group className="mb-3">
              <Form.Label>Phone Number</Form.Label>
              <Form.Control
                type="text"
                placeholder="Enter phone number to receive bill via SMS"
                value={billPhone}
                onChange={(e) => setBillPhone(e.target.value)}
              />
              {customerForm.phone && (
                <Form.Text className="text-muted">
                  Customer phone: {customerForm.phone}
                </Form.Text>
              )}
            </Form.Group>
          </Modal.Body>
          <Modal.Footer>
            <Button variant="secondary" onClick={() => setShowPaymentModal(false)}>
              Cancel
            </Button>
            <Button variant="success" type="submit" disabled={loading}>
              {loading ? 'Processing...' : 'Complete Payment'}
            </Button>
          </Modal.Footer>
        </Form>
      </Modal>
    </>
  );
}

export default CashierDashboard;

