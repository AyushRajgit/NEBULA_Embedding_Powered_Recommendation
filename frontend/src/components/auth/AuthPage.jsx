import { useCallback, useMemo, useState } from 'react';
import { ArrowLeft, ArrowRight, Check, CheckCircle2, Eye, EyeOff, Fingerprint, LoaderCircle, LockKeyhole, Mail, ShieldCheck, UserRound } from 'lucide-react';
import { Link, useNavigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import AuthBrand from './AuthBrand';
import GoogleSignInButton from './GoogleSignInButton';

function getErrorMessage(error) {
  return error?.response?.data?.message || error?.response?.data?.error || 'We could not reach the authentication service. Check that the backend is running and try again.';
}

function PasswordField({ id, label, value, onChange, placeholder, autoComplete, error }) {
  const [visible, setVisible] = useState(false);
  return <label className="auth-field" htmlFor={id}>
    <span className="auth-label">{label}</span>
    <span className={`auth-input-wrap ${error ? 'auth-input-wrap--error' : ''}`}>
      <LockKeyhole size={16} aria-hidden="true" />
      <input id={id} type={visible ? 'text' : 'password'} value={value} onChange={onChange} placeholder={placeholder} autoComplete={autoComplete} required />
      <button type="button" className="auth-visibility" onClick={() => setVisible(!visible)} aria-label={visible ? 'Hide password' : 'Show password'} aria-pressed={visible}>{visible ? <EyeOff size={16} /> : <Eye size={16} />}</button>
    </span>
    {error && <small className="auth-field-error">{error}</small>}
  </label>;
}

function EmailField({ value, onChange }) {
  return <label className="auth-field" htmlFor="email">
    <span className="auth-label">Email address</span>
    <span className="auth-input-wrap"><Mail size={16} aria-hidden="true" /><input id="email" type="email" value={value} onChange={onChange} placeholder="you@company.com" autoComplete="email" required /></span>
  </label>;
}

function StrengthMeter({ password }) {
  const score = useMemo(() => [password.length >= 8, /[A-Z]/.test(password) && /[a-z]/.test(password), /\d/.test(password), /[^A-Za-z0-9]/.test(password)].filter(Boolean).length, [password]);
  const labels = ['Add 8+ characters', 'Getting stronger', 'Good strength', 'Strong password'];
  return <div className="auth-strength" aria-live="polite"><div className="auth-strength-bars" aria-hidden="true">{[1, 2, 3, 4].map((item) => <i key={item} className={item <= score ? `auth-strength-bar auth-strength-bar--${score}` : 'auth-strength-bar'} />)}</div><span>{password ? labels[Math.max(0, score - 1)] : 'Use 8+ characters for a stronger password'}</span></div>;
}

export default function AuthPage({ mode = 'login' }) {
  const isRegister = mode === 'register';
  const { login, loginWithGoogle, register } = useAuth();
  const navigate = useNavigate();
  const [fullName, setFullName] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [rememberMe, setRememberMe] = useState(false);
  const [acceptedTerms, setAcceptedTerms] = useState(false);
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(false);

  const submit = async (event) => {
    event.preventDefault();
    setError('');
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim())) return setError('Enter a valid email address.');
    if (isRegister && fullName.trim().length < 2) return setError('Enter your full name to create an account.');
    if (!password || (isRegister && password.length < 8)) return setError(isRegister ? 'Choose a password with at least 8 characters.' : 'Enter your password.');
    if (isRegister && password.length > 72) return setError('Choose a password with no more than 72 characters.');
    if (isRegister && password !== confirmPassword) return setError('Your passwords do not match.');
    if (isRegister && !acceptedTerms) return setError('Please accept the terms to create your account.');
    setLoading(true);
    try {
      if (isRegister) await register({ fullName: fullName.trim(), email: email.trim(), password });
      else await login({ email: email.trim(), password, rememberMe });
      navigate('/auth/success', { replace: true });
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  };

  const completeGoogleSignIn = useCallback(async (credential) => {
    setError('');
    setLoading(true);
    try {
      await loginWithGoogle(credential);
      navigate('/auth/success', { replace: true });
    } catch (requestError) {
      setError(getErrorMessage(requestError));
    } finally {
      setLoading(false);
    }
  }, [loginWithGoogle, navigate]);

  return <div className="auth-layout">
    <AuthBrand />
    <main className="auth-main-panel">
      <div className="auth-main-top"><span><i /> SECURE ACCESS</span><Link to="/login" className="auth-mobile-brand"><span className="auth-brand-mark"><span /></span> NEBULA</Link><span>NEBULA <b>·</b> 01 / 02</span></div>
      <section className="auth-form-card" aria-labelledby="auth-heading">
        <div className="auth-card-symbol"><Fingerprint size={20} /></div>
        <span className="auth-eyebrow">{isRegister ? 'YOUR SPACE IN THE UNIVERSE' : 'YOUR INTELLIGENCE, RECONNECTED'}</span>
        <h2 id="auth-heading">{isRegister ? 'Create your account' : 'Welcome back'}<span>.</span></h2>
        <p className="auth-subtitle">{isRegister ? 'Start exploring a more connected world of information.' : 'Sign in to continue your journey.'}</p>

        <form className="auth-form" onSubmit={submit} noValidate>
          {error && <div className="auth-alert" role="alert"><ShieldCheck size={17} /><span>{error}</span></div>}
          {isRegister && <label className="auth-field" htmlFor="fullName"><span className="auth-label">Full name</span><span className="auth-input-wrap"><UserRound size={16} aria-hidden="true" /><input id="fullName" type="text" value={fullName} onChange={(event) => setFullName(event.target.value)} placeholder="Your name" autoComplete="name" minLength="2" required /></span></label>}
          <EmailField value={email} onChange={(event) => setEmail(event.target.value)} />
          <PasswordField id="password" label="Password" value={password} onChange={(event) => setPassword(event.target.value)} placeholder={isRegister ? 'At least 8 characters' : 'Enter your password'} autoComplete={isRegister ? 'new-password' : 'current-password'} />
          {isRegister && <><StrengthMeter password={password} /><PasswordField id="confirmPassword" label="Confirm password" value={confirmPassword} onChange={(event) => setConfirmPassword(event.target.value)} placeholder="Re-enter your password" autoComplete="new-password" error={confirmPassword && confirmPassword !== password ? 'Passwords do not match.' : ''} /></>}
          {!isRegister ? <div className="auth-form-options"><label className="auth-check"><input type="checkbox" checked={rememberMe} onChange={(event) => setRememberMe(event.target.checked)} /><span className="auth-check-box"><Check size={12} /></span><span>Remember me</span></label><Link to="/forgot-password">Forgot password?</Link></div> : <label className="auth-check auth-terms"><input type="checkbox" checked={acceptedTerms} onChange={(event) => setAcceptedTerms(event.target.checked)} /><span className="auth-check-box"><Check size={12} /></span><span>I agree to the <span className="auth-terms-link">Terms of Service</span> and <span className="auth-terms-link">Privacy Policy</span>.</span></label>}
          <button className="auth-submit" type="submit" disabled={loading} aria-busy={loading}>{loading ? <LoaderCircle className="auth-spin" size={17} /> : null}<span>{loading ? (isRegister ? 'Creating account…' : 'Signing in…') : (isRegister ? 'Create account' : 'Sign in')}</span>{!loading && <ArrowRight size={16} />}</button>
        </form>

        {!isRegister && <><div className="auth-divider"><span /> OR <span /></div><GoogleSignInButton clientId={import.meta.env.VITE_GOOGLE_CLIENT_ID} onCredential={completeGoogleSignIn} disabled={loading} /></>}
        <p className="auth-switch">{isRegister ? 'Already have an account?' : 'New to NEBULA?'} <Link to={isRegister ? '/login' : '/register'}>{isRegister ? 'Sign in' : 'Create an account'} <ArrowRight size={13} /></Link></p>
        <div className="auth-security-note"><span><ShieldCheck size={15} /></span><p><strong>Your privacy is protected</strong><br />Passwords are securely hashed. Your password is never stored in this browser.</p></div>
      </section>
      <footer className="auth-main-footer"><Link to="/verify-email">EMAIL VERIFICATION</Link><Link to="/forgot-password">ACCOUNT RECOVERY</Link><span>ENCRYPTED SESSION <i /></span></footer>
    </main>
  </div>;
}
