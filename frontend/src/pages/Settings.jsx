import { useState } from 'react';
import { AlertTriangle, Check, CloudDownload, Database, LoaderCircle, RotateCcw, Settings2, Sparkles, Zap } from 'lucide-react';
import { useAuth } from '../context/AuthContext';
import { usePreferences } from '../context/PreferencesContext';
import { useSearchHistory } from '../context/SearchHistoryContext';
import { buildMovieVectorIndex } from '../services/embeddingService';
import { importPopularMoviePage } from '../services/adminService';

function Toggle({ checked, onChange, label }) {
  return <button className={`setting-toggle ${checked ? 'setting-toggle--on' : ''}`} role="switch" aria-checked={checked} aria-label={label} onClick={() => onChange(!checked)}><span /></button>;
}

export default function Settings() {
  const preferences = usePreferences();
  const { user } = useAuth();
  const { clear: clearHistory } = useSearchHistory();
  const [cleared, setCleared] = useState(false);
  const [tmdbPage, setTmdbPage] = useState('1');
  const [tmdbImport, setTmdbImport] = useState({ loading: false, status: '', message: '' });
  const [vectorIndex, setVectorIndex] = useState({ loading: false, status: '', message: '' });
  const eraseHistory = () => { clearHistory(); setCleared(true); window.setTimeout(() => setCleared(false), 2200); };
  const importMovies = async () => {
    const page = Number(tmdbPage);
    if (!Number.isInteger(page) || page < 1) {
      setTmdbImport({ loading: false, status: 'failure', message: 'Enter a TMDB page number of 1 or higher.' });
      return;
    }
    setTmdbImport({ loading: true, status: '', message: '' });
    try {
      const movies = await importPopularMoviePage(page);
      if (!Array.isArray(movies)) throw new Error('The TMDB endpoint returned an unexpected response.');
      setTmdbImport({
        loading: false,
        status: 'success',
        message: movies.length
          ? `Fetched and saved ${movies.length} movies from TMDB page ${page}. Rebuild the vector index to include them in search.`
          : `TMDB page ${page} returned no movies.`,
      });
    } catch (error) {
      setTmdbImport({
        loading: false,
        status: 'failure',
        message: error?.response?.data?.message || error?.message || 'Could not import movies from TMDB.',
      });
    }
  };
  const createVectorIndex = async () => {
    setVectorIndex({ loading: true, status: '', message: '' });
    try {
      const result = await buildMovieVectorIndex();
      const status = String(result?.status || '').toUpperCase();
      setVectorIndex({
        loading: false,
        status: status === 'SUCCESS' ? 'success' : 'failure',
        message: result?.message || (status === 'SUCCESS' ? 'Vector index is ready.' : 'The backend could not build the vector index.'),
      });
    } catch (error) {
      setVectorIndex({
        loading: false,
        status: 'failure',
        message: error?.response?.data?.message || error?.message || 'Could not reach the vector index endpoint.',
      });
    }
  };
  return <div className="settings-page">
    <div className="page-heading"><div><span className="eyebrow"><Settings2 size={12} /> PERSONALIZE YOUR EXPERIENCE</span><h1>NEBULA <em>settings.</em></h1><p>Fine-tune the way you explore movie meaning.</p></div></div>
    <section className="settings-group"><div className="settings-group-heading"><span className="settings-group-icon"><Zap size={16} /></span><div><h2>Experience</h2><p>Motion and recommendation display preferences.</p></div></div>
      <div className="settings-row"><div><strong>Cinematic motion</strong><span>Enable orbital, particle, and page transition animations.</span></div><Toggle checked={preferences.motionEffects} onChange={(value) => preferences.update('motionEffects', value)} label="Cinematic motion" /></div>
      <div className="settings-row"><div><strong>Show similarity values</strong><span>Display cosine similarity on live results. Sample picks remain marked as demos.</span></div><Toggle checked={preferences.showSimilarity} onChange={(value) => preferences.update('showSimilarity', value)} label="Show similarity values" /></div>
    </section>
    {user?.role === 'ADMIN' && <section className="settings-group"><div className="settings-group-heading"><span className="settings-group-icon"><Database size={16} /></span><div><h2>Admin data tools</h2><p>Import movies and refresh the vector index. These actions require an admin account.</p></div></div>
      <div className="settings-row settings-admin-row"><div><strong>Import popular movies from TMDB</strong><span>Fetch and save one page of popular movies. Re-imports update existing movie records.</span></div><div className="settings-admin-actions"><label className="settings-page-input">Page<input type="number" min="1" step="1" value={tmdbPage} onChange={(event) => setTmdbPage(event.target.value)} aria-label="TMDB page number" disabled={tmdbImport.loading || vectorIndex.loading} /></label><button className="settings-action" onClick={importMovies} disabled={tmdbImport.loading || vectorIndex.loading} aria-busy={tmdbImport.loading}>{tmdbImport.loading ? <LoaderCircle className="settings-spin" size={14} /> : <CloudDownload size={14} />}{tmdbImport.loading ? 'Importing…' : 'Import page'}</button></div></div>
      {!tmdbImport.loading && tmdbImport.message && <p className={`vector-index-feedback vector-index-feedback--${tmdbImport.status}`}>{tmdbImport.status === 'success' ? <Check size={13} /> : <AlertTriangle size={13} />}{tmdbImport.message}</p>}
      {tmdbImport.loading && <p className="vector-index-feedback">Requesting the selected movie page from TMDB and saving it to the database…</p>}
      <div className="settings-row settings-admin-row"><div><strong>Build or refresh movie vectors</strong><span>Run after importing or changing movies. This can take several minutes.</span></div><button className="settings-action" onClick={createVectorIndex} disabled={vectorIndex.loading || tmdbImport.loading} aria-busy={vectorIndex.loading}>{vectorIndex.loading ? <LoaderCircle className="settings-spin" size={14} /> : <Database size={14} />}{vectorIndex.loading ? 'Building index…' : 'Build vector index'}</button></div>
      {vectorIndex.loading && <p className="vector-index-feedback">Generating and saving movie vectors. This may take several minutes; keep this page open.</p>}
      {!vectorIndex.loading && vectorIndex.message && <p className={`vector-index-feedback vector-index-feedback--${vectorIndex.status}`}>{vectorIndex.status === 'success' ? <Check size={13} /> : <AlertTriangle size={13} />}{vectorIndex.message}</p>}
    </section>}
    <section className="settings-group"><div className="settings-group-heading"><span className="settings-group-icon"><Sparkles size={16} /></span><div><h2>Local data</h2><p>Your watchlist and search history stay in this browser.</p></div></div>
      <div className="settings-row"><div><strong>Clear search history</strong><span>Remove saved queries from this device.</span></div><button className="settings-action" onClick={eraseHistory}>{cleared ? <Check size={14} /> : <RotateCcw size={14} />}{cleared ? 'Cleared' : 'Clear history'}</button></div>
    </section>
    <p className="settings-footnote">NEBULA sends natural-language search requests to the configured Spring Boot API. The demo archive and Vector Universe projection are local illustrations.</p>
  </div>;
}
