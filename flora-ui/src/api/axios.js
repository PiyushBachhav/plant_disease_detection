import axios from 'axios';

const api = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

// Attach JWT token to every request
api.interceptors.request.use((config) => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// Global error handler — redirect to /login on 401
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      localStorage.removeItem('user');
      if (window.location.pathname !== '/login') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

// ── Auth ─────────────────────────────────────────
export const authAPI = {
  login:  (data) => api.post('/auth/login', data),
  signup: (data) => api.post('/auth/signup', data),
  google: (data) => api.post('/auth/google', data),
};

// ── Diagnoses ────────────────────────────────────
export const diagnosisAPI = {
  getAll:    ()     => api.get('/diagnoses'),
  getById:   (id)   => api.get(`/diagnoses/${id}`),
  create:    (formData) => api.post('/diagnoses', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
  }),
  approve:   (id, data) => api.post(`/diagnoses/${id}/approve`, data),
  assign:    (id, data) => api.post(`/diagnoses/${id}/assign`, data),
};

// ── Dashboard ────────────────────────────────────
export const dashboardAPI = {
  getSummary:       () => api.get('/dashboard/summary'),
  getDiseaseTrends: () => api.get('/dashboard/disease-trends'),
};

// ── Sections ─────────────────────────────────────
export const sectionAPI = {
  getAll:  ()           => api.get('/sections'),
  getById: (id)         => api.get(`/sections/${id}`),
  create:  (name, desc) => api.post(`/sections?name=${encodeURIComponent(name)}${desc ? `&description=${encodeURIComponent(desc)}` : ''}`),
  update:  (id, name, desc) => api.put(`/sections/${id}?name=${encodeURIComponent(name)}${desc ? `&description=${encodeURIComponent(desc)}` : ''}`),
  delete:  (id)         => api.delete(`/sections/${id}`),
};

// ── Plant Inventory ──────────────────────────────
export const plantAPI = {
  getAll:  () => api.get('/plant-inventory'),
  getById: (id) => api.get(`/plant-inventory/${id}`),
  create:  (data) => api.post('/plant-inventory', data),
  delete:  (id) => api.delete(`/plant-inventory/${id}`),
};

// ── Tasks ────────────────────────────────────────
export const taskAPI = {
  getAll: () => api.get('/tasks'),
  updateStatus: (id, status) => api.patch(`/tasks/${id}/status?status=${status}`),
};

export default api;
