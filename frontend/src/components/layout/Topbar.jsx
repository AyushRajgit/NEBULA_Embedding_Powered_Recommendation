import { useEffect, useRef, useState } from 'react';
import { Bell, ChevronDown, Command, Menu, Search, X } from 'lucide-react';
import { useLocation, useNavigate } from 'react-router-dom';
import { useSearchHistory } from '../../context/SearchHistoryContext';
import { useAuth } from '../../context/AuthContext';

export default function Topbar({ onMenuClick }) {
  const [query, setQuery] = useState('');
  const [focused, setFocused] = useState(false);
  const [popover, setPopover] = useState('');
  const inputRef = useRef(null);
  const navigate = useNavigate();
  const location = useLocation();
  const { add } = useSearchHistory();
  const { user, logout } = useAuth();

  useEffect(() => {
    const onKey = (event) => {
      if ((event.ctrlKey || event.metaKey) && event.key.toLowerCase() === 'k') {
        event.preventDefault();
        inputRef.current?.focus();
      }
      if (event.key === 'Escape') {
        setPopover('');
        inputRef.current?.blur();
      }
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, []);

  useEffect(() => { setQuery(''); }, [location.pathname, location.search]);

  const submit = (event) => {
    event.preventDefault();
    const value = query.trim();
    if (!value) return inputRef.current?.focus();
    add(value);
    setPopover('');
    navigate(`/search?q=${encodeURIComponent(value)}`);
  };

  return <header className="topbar">
    <button className="topbar-menu" onClick={onMenuClick} aria-label="Open navigation"><Menu size={19} /></button>
    <form className={`global-search ${focused ? 'global-search--focused' : ''}`} onSubmit={submit}>
      <Search size={17} />
      <input ref={inputRef} value={query} onChange={(event) => setQuery(event.target.value)} onFocus={() => setFocused(true)} onBlur={() => setFocused(false)} placeholder="Search movies, genres, or describe your mood..." aria-label="Search movies or describe your mood" />
      {query && <button type="button" className="search-clear" aria-label="Clear search" onClick={() => { setQuery(''); inputRef.current?.focus(); }}><X size={14} /></button>}
      <kbd><Command size={10} /> K</kbd>
    </form>
    <div className="topbar-actions">
      <div className="topbar-popover-anchor">
        <button className={`topbar-icon ${popover === 'notifications' ? 'topbar-icon--active' : ''}`} onClick={() => setPopover(popover === 'notifications' ? '' : 'notifications')} aria-label="Notifications"><Bell size={18} /><i /></button>
        {popover === 'notifications' && <div className="topbar-popover notification-popover"><strong>You’re all caught up</strong><p>Your next movie discovery is only a search away.</p><button onClick={() => { setPopover(''); navigate('/search'); }}>Start a semantic search <Search size={13} /></button></div>}
      </div>
      <div className="topbar-popover-anchor">
        <button className="profile-trigger" onClick={() => setPopover(popover === 'profile' ? '' : 'profile')} aria-expanded={popover === 'profile'} aria-label="Open account menu"><span className="profile-avatar">{user?.fullName?.charAt(0)?.toUpperCase() || 'N'}</span><ChevronDown size={13} /></button>
        {popover === 'profile' && <div className="topbar-popover profile-popover"><span className="profile-caption">SIGNED IN AS</span><strong>{user?.fullName || 'NEBULA member'}</strong><p>{user?.email}</p><button onClick={() => { setPopover(''); navigate('/watchlist'); }}>My Watchlist</button><button onClick={() => { setPopover(''); navigate('/settings'); }}>Settings</button><button onClick={() => { setPopover(''); logout(); navigate('/login', { replace: true }); }}>Sign out</button></div>}
      </div>
    </div>
  </header>;
}
