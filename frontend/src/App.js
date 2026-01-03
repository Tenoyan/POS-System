import React from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './components/Login';
import OwnerDashboard from './components/OwnerDashboard';
import CashierDashboard from './components/CashierDashboard';
import { AuthProvider, useAuth } from './context/AuthContext';

function PrivateRoute({ children, requiredRole }) {
  const { user, isAuthenticated } = useAuth();
  
  if (!isAuthenticated) {
    return <Navigate to="/login" />;
  }
  
  if (requiredRole && user?.role !== requiredRole) {
    return <Navigate to="/login" />;
  }
  
  return children;
}

function AppRoutes() {
  const { user } = useAuth();
  
  return (
    <Routes>
      <Route path="/login" element={<Login />} />
      <Route 
        path="/owner/*" 
        element={
          <PrivateRoute requiredRole="OWNER">
            <OwnerDashboard />
          </PrivateRoute>
        } 
      />
      <Route 
        path="/cashier/*" 
        element={
          <PrivateRoute requiredRole="CASHIER">
            <CashierDashboard />
          </PrivateRoute>
        } 
      />
      <Route path="/" element={<Navigate to="/login" />} />
    </Routes>
  );
}

function App() {
  return (
    <AuthProvider>
      <Router>
        <AppRoutes />
      </Router>
    </AuthProvider>
  );
}

export default App;

