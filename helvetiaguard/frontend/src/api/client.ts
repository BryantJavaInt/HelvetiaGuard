import axios from 'axios';

const apiClient = axios.create({
  baseURL: '/api',
  headers: { 'Content-Type': 'application/json' },
});

// Token is injected at login and stored in module scope (not localStorage)
let _token: string | null = null;

export function setToken(token: string | null) {
  _token = token;
}

apiClient.interceptors.request.use((config) => {
  if (_token) {
    config.headers.Authorization = `Bearer ${_token}`;
  }
  return config;
});

export default apiClient;
