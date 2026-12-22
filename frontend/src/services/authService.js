import { api } from './api';

export async function signIn({ email, password, rememberMe }) {
  const { data } = await api.post('/api/auth/login', { email, password, rememberMe });
  return data;
}

export async function signInWithGoogle(credential) {
  const { data } = await api.post('/api/auth/google', { credential });
  return data;
}

export async function signUp({ fullName, email, password }) {
  const { data } = await api.post('/api/auth/register', { fullName, email, password });
  return data;
}

export async function getCurrentUser() {
  const { data } = await api.get('/api/auth/me');
  return data;
}
