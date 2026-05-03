import { BrowserRouter, Routes, Route, Navigate } from 'react-router-dom';
import { AuthProvider, useAuth } from './context/AuthContext';
import Layout from './components/Layout';
import LoginPage from './pages/LoginPage';
import DashboardPage from './pages/DashboardPage';
import DiagnosesListPage from './pages/DiagnosesListPage';
import NewDiagnosisPage from './pages/NewDiagnosisPage';
import DiagnosisDetailPage from './pages/DiagnosisDetailPage';
import SectionsPage from './pages/SectionsPage';
import PlantsPage from './pages/PlantsPage';
import TasksPage from './pages/TasksPage';

function ProtectedRoute({ children }) {
  const { isAuthenticated } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return children;
}

function AppRoutes() {
  const { isAuthenticated } = useAuth();

  return (
    <Routes>
      <Route path="/login" element={isAuthenticated ? <Navigate to="/" replace /> : <LoginPage />} />
      <Route path="/" element={<ProtectedRoute><Layout /></ProtectedRoute>}>
        <Route index element={<DashboardPage />} />
        <Route path="plants" element={<PlantsPage />} />
        <Route path="diagnoses" element={<DiagnosesListPage />} />
        <Route path="diagnoses/new" element={<NewDiagnosisPage />} />
        <Route path="diagnoses/:id" element={<DiagnosisDetailPage />} />
        <Route path="sections" element={<SectionsPage />} />
        <Route path="tasks" element={<TasksPage />} />
      </Route>
      <Route path="*" element={<Navigate to="/" replace />} />
    </Routes>
  );
}

import { GoogleOAuthProvider } from '@react-oauth/google';

export default function App() {
  return (
    <GoogleOAuthProvider clientId="183594938558-04qekq0v4ekai0pjvsjeibo28bctnc9g.apps.googleusercontent.com">
      <AuthProvider>
        <BrowserRouter>
          <AppRoutes />
        </BrowserRouter>
      </AuthProvider>
    </GoogleOAuthProvider>
  );
}
