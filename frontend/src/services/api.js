import axios from 'axios';

const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '';

const api = axios.create({
  baseURL: API_BASE_URL,
  timeout: 15000,
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use((config) => {
  const token = localStorage.getItem('pantry_noir_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !window.location.pathname.startsWith('/auth')) {
      localStorage.removeItem('pantry_noir_token');
      localStorage.removeItem('pantry_noir_user');
    }
    return Promise.reject(error);
  }
);

export const authApi = {
  register: (payload) => api.post('/api/auth/register', payload),
  login: (payload) => api.post('/api/auth/login', payload),
  me: () => api.get('/api/auth/me'),
};

export const pantryApi = {
  list: (params) => api.get('/api/pantry', { params }),
  urgent: (limit = 3) => api.get('/api/pantry/urgent', { params: { limit } }),
  summary: () => api.get('/api/pantry/summary'),
  create: (payload) => api.post('/api/pantry', payload),
  update: (id, payload) => api.put(`/api/pantry/${id}`, payload),
  remove: (id) => api.delete(`/api/pantry/${id}`),
};

export const recipeApi = {
  recommendations: (category = 'All', limit = 18) =>
    api.get('/api/recipes/recommendations', { params: { category, limit } }),
  detail: (mealId) => api.get(`/api/recipes/${mealId}`),
  categories: () => api.get('/api/recipes/categories'),
  search: (query) => api.get('/api/recipes/search', { params: { query } }),
};

export const cookingApi = {
  confirm: (mealId, payload) => api.post(`/api/cooking/${mealId}/confirm`, payload),
  history: () => api.get('/api/cooking/history'),
  detail: (id) => api.get(`/api/cooking/history/${id}`),
};

export const impactApi = {
  summary: () => api.get('/api/impact/summary'),
  achievements: () => api.get('/api/impact/achievements'),
  history: () => api.get('/api/impact/history'),
};

export default api;
