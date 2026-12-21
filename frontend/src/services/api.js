import axios from 'axios';

// Set VITE_API_BASE_URL in production. In development Vite proxies /api to Spring Boot.
export const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '',
  // The semantic backend currently builds movie embeddings before responding.
  timeout: 360000,
  headers: { 'Content-Type': 'application/json' },
});

api.interceptors.request.use((config) => {
  const token = window.localStorage.getItem('nebula.accessToken')
    || window.sessionStorage.getItem('nebula.accessToken');
  if (token) config.headers.Authorization = `Bearer ${token}`;
  return config;
});

api.interceptors.response.use((response) => response, (error) => {
  const requestUrl = error?.config?.url || '';
  const hadToken = Boolean(error?.config?.headers?.Authorization);
  if (error?.response?.status === 401 && hadToken && !requestUrl.includes('/api/auth/')) {
    window.dispatchEvent(new CustomEvent('nebula:session-expired'));
  }
  return Promise.reject(error);
});
