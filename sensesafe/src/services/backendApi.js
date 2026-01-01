// SenseSafe Backend API Integration
// Connects to FastAPI backend (Python) on port 8000

import axios from 'axios';

// Backend configuration
const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8000';

// Create axios instance with default config
const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 30000,
  headers: {
    'Content-Type': 'application/json',
  },
});

// Request interceptor to add auth token
apiClient.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('auth_token');
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);

// Response interceptor for error handling
apiClient.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      // Token expired or invalid
      localStorage.removeItem('auth_token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

// ==================== AUTHENTICATION ====================

export const register = async (userData) => {
  const response = await apiClient.post('/api/auth/register', userData);
  return response.data;
};

export const login = async (credentials) => {
  const response = await apiClient.post('/api/auth/login', credentials);
  if (response.data.access_token) {
    localStorage.setItem('auth_token', response.data.access_token);
  }
  return response.data;
};

export const getCurrentUser = async () => {
  const response = await apiClient.get('/api/auth/me');
  return response.data;
};

export const logout = () => {
  localStorage.removeItem('auth_token');
};

// ==================== INCIDENTS ====================

export const reportIncident = async (incidentData) => {
  const response = await apiClient.post('/api/incidents', incidentData);
  return response.data;
};

export const getMyIncidents = async (page = 1, pageSize = 20) => {
  const response = await apiClient.get('/api/incidents/user', {
    params: { page, page_size: pageSize },
  });
  return response.data;
};

export const getIncident = async (incidentId) => {
  const response = await apiClient.get(`/api/incidents/${incidentId}`);
  return response.data;
};

export const getAllIncidents = async (page = 1, pageSize = 50) => {
  const response = await apiClient.get('/api/admin/incidents', {
    params: { page, page_size: pageSize },
  });
  return response.data;
};

export const updateIncidentStatus = async (incidentId, status, notes = '') => {
  const response = await apiClient.patch(`/api/admin/incidents/${incidentId}/status`, {
    status,
    notes,
  });
  return response.data;
};

// ==================== SOS ALERTS ====================

export const sendSOS = async (sosData) => {
  const response = await apiClient.post('/api/sos', sosData);
  return response.data;
};

export const getMySOS = async (page = 1, pageSize = 20) => {
  const response = await apiClient.get('/api/sos/user', {
    params: { page, page_size: pageSize },
  });
  return response.data;
};

export const getAllSOS = async (page = 1, pageSize = 50) => {
  const response = await apiClient.get('/api/admin/sos', {
    params: { page, page_size: pageSize },
  });
  return response.data;
};

// ==================== DISASTER ALERTS ====================

export const createAlert = async (alertData) => {
  const response = await apiClient.post('/api/alerts', alertData);
  return response.data;
};

export const getAlerts = async (page = 1, pageSize = 50) => {
  const response = await apiClient.get('/api/alerts', {
    params: { page, page_size: pageSize },
  });
  return response.data;
};

// ==================== ADMIN DASHBOARD ====================

export const getDashboardStats = async () => {
  const response = await apiClient.get('/api/admin/dashboard/stats');
  return response.data;
};

export const getUsers = async (page = 1, pageSize = 50) => {
  const response = await apiClient.get('/api/admin/users', {
    params: { page, page_size: pageSize },
  });
  return response.data;
};

// ==================== MESSAGES ====================

export const getMessages = async (page = 1, pageSize = 50) => {
  const response = await apiClient.get('/api/messages', {
    params: { page, page_size: pageSize },
  });
  return response.data;
};

export const markMessageAsRead = async (messageId) => {
  const response = await apiClient.patch(`/api/messages/${messageId}/read`);
  return response.data;
};

// ==================== HEALTH CHECK ====================

export const healthCheck = async () => {
  const response = await apiClient.get('/health');
  return response.data;
};

export default apiClient;
