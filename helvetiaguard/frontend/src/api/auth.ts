import apiClient from './client';
import type { TokenResponse } from '../types';

export const authApi = {
  register: (email: string, password: string, role?: string) =>
    apiClient.post<TokenResponse>('/auth/register', { email, password, role }),

  login: (email: string, password: string) =>
    apiClient.post<TokenResponse>('/auth/login', { email, password }),
};
