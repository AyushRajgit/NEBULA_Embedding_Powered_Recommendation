import { ArrowUpRight, Orbit } from 'lucide-react';

const nodes = [
  [82, 75, 4], [167, 45, 3], [216, 105, 5], [286, 60, 3], [338, 123, 4],
  [123, 155, 3], [183, 205, 5], [262, 168, 4], [321, 220, 3], [98, 252, 4],
  [155, 292, 3], [236, 278, 4], [298, 327, 5], [369, 289, 3], [218, 360, 3],
];
const edges = [[0,1],[0,5],[1,2],[1,3],[2,3],[2,6],[2,7],[3,4],[4,7],[4,8],[5,6],[5,9],[6,7],[6,10],[6,11],[7,8],[7,11],[8,12],[8,13],[9,10],[10,11],[10,14],[11,12],[12,13],[12,14]];

function VectorField() {
  return <div className="auth-vector-field" aria-hidden="true">
    <div className="auth-vector-halo auth-vector-halo--one" />
    <div className="auth-vector-halo auth-vector-halo--two" />
    <svg viewBox="0 0 450 405" role="presentation">
      {edges.map(([from, to]) => <line key={`${from}-${to}`} x1={nodes[from][0]} y1={nodes[from][1]} x2={nodes[to][0]} y2={nodes[to][1]} />)}
      {nodes.map(([x, y, r], index) => <circle key={index} cx={x} cy={y} r={r} className={index % 3 === 0 ? 'auth-vector-node auth-vector-node--bright' : 'auth-vector-node'} />)}
      <circle cx="218" cy="205" r="84" className="auth-vector-ring" />
      <circle cx="218" cy="205" r="115" className="auth-vector-ring auth-vector-ring--outer" />
    </svg>
    <span className="auth-vector-tag auth-vector-tag--a"><i /> VECTOR SPACE <b>3D</b></span>
    <span className="auth-vector-tag auth-vector-tag--b"><Orbit size={12} /> EMBEDDING LAYER <b>768d</b></span>
    <span className="auth-vector-coordinate">x 0.847<br />y -0.291<br />z 0.562</span>
  </div>;
}

export default function AuthBrand() {
  return <aside className="auth-brand-panel">
    <div className="auth-brand-noise" aria-hidden="true" />
    <a href="/login" className="auth-brand-lockup" aria-label="NEBULA home">
      <span className="auth-brand-mark"><span /></span>
      <span className="auth-brand-name">NEBULA</span>
    </a>
    <div className="auth-brand-copy">
      <span className="auth-kicker"><i /> INTELLIGENCE, IN A NEW DIMENSION</span>
      <h1>Embeddings.<br /><em>Vectors.</em><br />Intelligence.</h1>
      <p>Discover a smarter way to explore information through semantic intelligence.</p>
    </div>
    <VectorField />
    <div className="auth-brand-footer"><span>© 2026 NEBULA INTELLIGENCE</span><span>BUILT FOR THE CURIOUS <ArrowUpRight size={13} /></span></div>
  </aside>;
}
