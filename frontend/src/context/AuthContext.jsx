import { createContext, useContext, useEffect, useMemo, useState } from 'react';
import { getCurrentUser, signIn, signInWithGoogle, signUp } from '../services/authService';

const AuthContext = createContext(null);
const TOKEN_KEY = 'nebula.accessToken';
const USER_KEY = 'nebula.user';

function findStoredSession() {
  for (const storage of [window.localStorage, window.sessionStorage]) {
    const token = storage.getItem(TOKEN_KEY);
    if (!token) continue;
    try { return { storage, token, user: JSON.parse(storage.getItem(USER_KEY) || 'null') }; }
    catch { return { storage, token, user: null }; }
  }
  return null;
}

function clearStoredSession() {
  for (const storage of [window.localStorage, window.sessionStorage]) {
    storage.removeItem(TOKEN_KEY);
    storage.removeItem(USER_KEY);
  }
}

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [ready, setReady] = useState(false);
  const [sessionExpired, setSessionExpired] = useState(false);

  useEffect(() => {
    const stored = findStoredSession();
    const expire = () => {
      clearStoredSession();
      setUser(null);
      setSessionExpired(true);
      setReady(true);
    };
    window.addEventListener('nebula:session-expired', expire);
    if (!stored) {
      setReady(true);
      return () => window.removeEventListener('nebula:session-expired', expire);
    }

    setUser(stored.user);
    getCurrentUser()
      .then((currentUser) => setUser(currentUser))
      .catch((error) => {
        if (error?.response?.status === 401) expire();
      })
      .finally(() => setReady(true));
    return () => window.removeEventListener('nebula:session-expired', expire);
  }, []);

  const saveSession = (payload, rememberMe) => {
    clearStoredSession();
    const storage = rememberMe ? window.localStorage : window.sessionStorage;
    storage.setItem(TOKEN_KEY, payload.accessToken);
    storage.setItem(USER_KEY, JSON.stringify(payload.user));
    setUser(payload.user);
    setSessionExpired(false);
    setReady(true);
  };

  const value = useMemo(() => ({
    user,
    ready,
    sessionExpired,
    isAuthenticated: Boolean(user),
    login: async (credentials) => {
      const result = await signIn(credentials);
      saveSession(result, credentials.rememberMe);
      return result.user;
    },
    loginWithGoogle: async (credential) => {
      const result = await signInWithGoogle(credential);
      saveSession(result, false);
      return result.user;
    },
    register: async (details) => {
      const result = await signUp(details);
      saveSession(result, false);
      return result.user;
    },
    logout: () => {
      clearStoredSession();
      setUser(null);
      setSessionExpired(false);
    },
    clearExpiredNotice: () => setSessionExpired(false),
  }), [user, ready, sessionExpired]);

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const context = useContext(AuthContext);
  if (!context) throw new Error('useAuth must be used inside AuthProvider.');
  return context;
}
