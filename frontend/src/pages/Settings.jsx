import { useState } from 'react';
import { AlertTriangle, Check, Database, LoaderCircle, RotateCcw, Settings2, Sparkles, Zap } from 'lucide-react';
import { usePreferences } from '../context/PreferencesContext';
import { useSearchHistory } from '../context/SearchHistoryContext';
import { buildMovieVectorIndex } from '../services/embeddingService';

function Toggle({ checked, onChange, label }) {
  return <button className={`setting-toggle ${checked ? 'setting-toggle--on' : ''}`} role="switch" aria-checked={checked} aria-label={label} onClick={() => onChange(!checked)}><span /></button>;
}

export default function Settings() {
  const preferences = usePreferences();
  const { clear: clearHistory } = useSearchHistory();
  const [cleared, setCleared] = useState(false);
  const [vectorIndex, setVectorIndex] = useState({ loading: false, status: '', message: '' });
  const eraseHistory = () => { clearHistory(); setCleared(true); window.setTimeout(() => setCleared(false), 2200); };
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
    <section className="settings-group"><div className="settings-group-heading"><span className="settings-group-icon"><Database size={16} /></span><div><h2>Vector database</h2><p>Prepare the movie vectors used by semantic search.</p></div></div>
      <div className="settings-row"><div><strong>Build or refresh movie vectors</strong><span>This can take about five minutes. Run after adding or updating database movies.</span></div><button className="settings-action" onClick={createVectorIndex} disabled={vectorIndex.loading} aria-busy={vectorIndex.loading}>{vectorIndex.loading ? <LoaderCircle className="settings-spin" size={14} /> : <Database size={14} />}{vectorIndex.loading ? 'Building index…' : 'Build vector index'}</button></div>
      {vectorIndex.loading && <p className="vector-index-feedback">Generating and saving movie vectors. This may take several minutes; keep this page open.</p>}
      {!vectorIndex.loading && vectorIndex.message && <p className={`vector-index-feedback vector-index-feedback--${vectorIndex.status}`}>{vectorIndex.status === 'success' ? <Check size={13} /> : <AlertTriangle size={13} />}{vectorIndex.message}</p>}
    </section>
    <section className="settings-group"><div className="settings-group-heading"><span className="settings-group-icon"><Sparkles size={16} /></span><div><h2>Local data</h2><p>Your watchlist and search history stay in this browser.</p></div></div>
      <div className="settings-row"><div><strong>Clear search history</strong><span>Remove saved queries from this device.</span></div><button className="settings-action" onClick={eraseHistory}>{cleared ? <Check size={14} /> : <RotateCcw size={14} />}{cleared ? 'Cleared' : 'Clear history'}</button></div>
    </section>
    <p className="settings-footnote">NEBULA sends natural-language search requests to the configured Spring Boot API. The demo archive and Vector Universe projection are local illustrations.</p>
  </div>;
}
