import React from 'react';
import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import { ProtectedRoute } from './components/common/ProtectedRoute';
import { AppLayout } from './components/layout/AppLayout';

// Auth Pages
import { LoginPage } from './pages/auth/LoginPage';
import { RegisterPage } from './pages/auth/RegisterPage';

// Customer Pages
import { CustomerDashboard } from './pages/customer/CustomerDashboard';
import { NewComplaintPage } from './pages/customer/NewComplaintPage';
import { ComplaintHistoryPage } from './pages/customer/ComplaintHistoryPage';

// Shared Ticket Details Page
import { TicketDetailsPage } from './pages/complaints/TicketDetailsPage';

// Staff Pages
import { StaffDashboard } from './pages/staff/StaffDashboard';
import { AssignedComplaintsPage } from './pages/staff/AssignedComplaintsPage';

// Admin Pages
import { AdminDashboard } from './pages/admin/AdminDashboard';
import { AllComplaintsPage } from './pages/admin/AllComplaintsPage';
import { StaffManagementPage } from './pages/admin/StaffManagementPage';
import { CategoryManagementPage } from './pages/admin/CategoryManagementPage';
import { ReportsAnalyticsPage } from './pages/admin/ReportsAnalyticsPage';

// Role-based Root Redirector
const RootRedirector: React.FC = () => {
  const { isAuthenticated, role, isLoading } = useAuth();
  if (isLoading) return null;
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  if (role === 'ROLE_ADMIN') return <Navigate to="/admin/dashboard" replace />;
  if (role === 'ROLE_SUPPORT_STAFF') return <Navigate to="/staff/dashboard" replace />;
  return <Navigate to="/customer/dashboard" replace />;
};

export const App: React.FC = () => {
  return (
    <AuthProvider>
      <BrowserRouter>
        <Routes>
          {/* Public Authentication Routes */}
          <Route path="/login" element={<LoginPage />} />
          <Route path="/register" element={<RegisterPage />} />

          {/* Root Redirector */}
          <Route path="/" element={<RootRedirector />} />

          {/* Authenticated Layout Wrapper */}
          <Route element={<AppLayout />}>
            {/* Customer Routes */}
            <Route element={<ProtectedRoute allowedRoles={['ROLE_CUSTOMER', 'ROLE_ADMIN']} />}>
              <Route path="/customer/dashboard" element={<CustomerDashboard />} />
              <Route path="/customer/new-complaint" element={<NewComplaintPage />} />
              <Route path="/customer/complaints/:id" element={<TicketDetailsPage />} />
              <Route path="/customer/history" element={<ComplaintHistoryPage />} />
            </Route>

            {/* Support Staff Routes */}
            <Route element={<ProtectedRoute allowedRoles={['ROLE_SUPPORT_STAFF', 'ROLE_ADMIN']} />}>
              <Route path="/staff/dashboard" element={<StaffDashboard />} />
              <Route path="/staff/assigned" element={<AssignedComplaintsPage />} />
              <Route path="/staff/complaints/:id" element={<TicketDetailsPage />} />
            </Route>

            {/* Admin Routes */}
            <Route element={<ProtectedRoute allowedRoles={['ROLE_ADMIN']} />}>
              <Route path="/admin/dashboard" element={<AdminDashboard />} />
              <Route path="/admin/complaints" element={<AllComplaintsPage />} />
              <Route path="/admin/complaints/:id" element={<TicketDetailsPage />} />
              <Route path="/admin/staff" element={<StaffManagementPage />} />
              <Route path="/admin/categories" element={<CategoryManagementPage />} />
              <Route path="/admin/reports" element={<ReportsAnalyticsPage />} />
            </Route>
          </Route>

          {/* Fallback */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </BrowserRouter>
    </AuthProvider>
  );
};

export default App;
