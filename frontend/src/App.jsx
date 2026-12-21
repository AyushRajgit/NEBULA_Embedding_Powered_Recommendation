import { useEffect } from 'react';
import { AnimatePresence, motion } from 'framer-motion';
import { BrowserRouter, Navigate, Outlet, Route, Routes, useLocation } from 'react-router-dom';
import AppLayout from './components/layout/AppLayout';
import AuthPage from './components/auth/AuthPage';
import { AccountInfoPage, AuthSuccessPage, SessionExpiredPage } from './components/auth/AuthStatusPage';
import Home from './pages/Home';
import SemanticSearch from './pages/SemanticSearch';
import VectorUniverse from './pages/VectorUniverse';
import Explore from './pages/Explore';
import DiscoverByMood from './pages/DiscoverByMood';
import MovieDetails from './pages/MovieDetails';
import Watchlist from './pages/Watchlist';
import History from './pages/History';
import Settings from './pages/Settings';
import { AuthProvider, useAuth } from './context/AuthContext';
import { WatchlistProvider } from './hooks/useWatchlist';
import { SearchHistoryProvider } from './context/SearchHistoryContext';
import { PreferencesProvider } from './context/PreferencesContext';
import { MovieCatalogProvider } from './context/MovieCatalogContext';

function ProtectedLayout() {
  const location = useLocation();
  const { ready, isAuthenticated, sessionExpired } = useAuth();
  useEffect(() => { window.scrollTo({ top: 0, behavior: 'auto' }); }, [location.pathname]);

  if (!ready) return <div className="auth-boot-screen"><span className="auth-boot-mark"><span /></span><p>Restoring secure session…</p></div>;
  if (sessionExpired) return <Navigate to="/session-expired" replace />;
  if (!isAuthenticated) return <Navigate to="/login" replace state={{ from: location.pathname }} />;

  return <AppLayout><AnimatePresence mode="wait"><motion.div key={`${location.pathname}${location.search}`} className="route-view" initial={{ opacity: 0, y: 7 }} animate={{ opacity: 1, y: 0 }} exit={{ opacity: 0, y: -5 }} transition={{ duration: .18 }}><Outlet /></motion.div></AnimatePresence></AppLayout>;
}

function AppRoutes() {
  return <Routes>
    <Route path="/login" element={<AuthPage mode="login" />} />
    <Route path="/register" element={<AuthPage mode="register" />} />
    <Route path="/forgot-password" element={<AccountInfoPage type="forgot" />} />
    <Route path="/reset-password" element={<AccountInfoPage type="reset" />} />
    <Route path="/verify-email" element={<AccountInfoPage type="verify" />} />
    <Route path="/auth/success" element={<AuthSuccessPage />} />
    <Route path="/session-expired" element={<SessionExpiredPage />} />
    <Route element={<ProtectedLayout />}>
      <Route path="/" element={<Home />} />
      <Route path="/search" element={<SemanticSearch />} />
      <Route path="/universe" element={<VectorUniverse />} />
      <Route path="/explore" element={<Explore />} />
      <Route path="/moods" element={<DiscoverByMood />} />
      <Route path="/movie/:id" element={<MovieDetails />} />
      <Route path="/watchlist" element={<Watchlist />} />
      <Route path="/history" element={<History />} />
      <Route path="/settings" element={<Settings />} />
      <Route path="/genres" element={<Navigate to="/moods" replace />} />
      <Route path="*" element={<Navigate to="/" replace />} />
    </Route>
  </Routes>;
}

export default function App() {
  return <BrowserRouter><AuthProvider><WatchlistProvider><SearchHistoryProvider><PreferencesProvider><MovieCatalogProvider><AppRoutes /></MovieCatalogProvider></PreferencesProvider></SearchHistoryProvider></WatchlistProvider></AuthProvider></BrowserRouter>;
}
