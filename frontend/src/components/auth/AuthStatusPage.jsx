import { ArrowLeft, ArrowRight, CheckCircle2, Clock3, MailCheck, ShieldAlert, ShieldCheck } from 'lucide-react';
import { Link, Navigate } from 'react-router-dom';
import { useAuth } from '../../context/AuthContext';
import AuthBrand from './AuthBrand';

const screenCopy = {
  forgot: { icon: MailCheck, eyebrow: 'ACCOUNT RECOVERY', title: 'Reset your password.', body: 'Password recovery is not enabled on this backend yet. No reset email has been sent. Ask your administrator to configure a recovery email provider.', action: 'Back to sign in', href: '/login' },
  reset: { icon: ShieldCheck, eyebrow: 'ACCOUNT RECOVERY', title: 'Choose a new password.', body: 'A secure reset link is required to change a password. Password reset tokens are not configured on this backend yet.', action: 'Back to sign in', href: '/login' },
  verify: { icon: MailCheck, eyebrow: 'EMAIL VERIFICATION', title: 'Verify your email.', body: 'Email verification is not configured for this backend yet. Your account can still sign in with the email and password you registered.', action: 'Continue to sign in', href: '/login' },
};

function AuthFrame({ eyebrow, title, body, icon: Icon, children }) {
  return <div className="auth-layout"><AuthBrand /><main className="auth-main-panel"><div className="auth-main-top"><span><i /> NEBULA ACCOUNT</span><span>SECURITY CENTER</span></div><section className="auth-form-card auth-info-card"><div className="auth-card-symbol"><Icon size={20} /></div><span className="auth-eyebrow">{eyebrow}</span><h2>{title}</h2><p className="auth-subtitle">{body}</p>{children}</section><footer className="auth-main-footer"><Link to="/login"><ArrowLeft size={12} /> BACK TO SIGN IN</Link><span>NEBULA SECURITY</span></footer></main></div>;
}

export function AccountInfoPage({ type }) {
  const copy = screenCopy[type];
  return <AuthFrame {...copy}><div className="auth-not-configured"><Clock3 size={16} /><span>SERVER FEATURE NOT CONFIGURED</span></div><Link className="auth-submit auth-info-action" to={copy.href}>{copy.action}<ArrowRight size={16} /></Link></AuthFrame>;
}

export function AuthSuccessPage() {
  const { isAuthenticated, user } = useAuth();
  if (!isAuthenticated) return <Navigate to="/login" replace />;
  return <AuthFrame eyebrow="IDENTITY CONFIRMED" title={`You’re in, ${user?.fullName?.split(' ')[0] || 'explorer'}.`} body="Your secure session is active. Your next discovery is waiting." icon={CheckCircle2}>
    <p className="auth-success-greeting">Welcome to NEBULA, <strong>{user?.fullName}</strong>.</p>
    <Link className="auth-submit auth-info-action" to="/">Explore NEBULA <ArrowRight size={16} /></Link>
  </AuthFrame>;
}

export function SessionExpiredPage() {
  const { logout } = useAuth();
  return <AuthFrame eyebrow="SESSION ENDED" title="Let’s reconnect." body="Your secure session has expired. Sign in again to continue where your curiosity leads." icon={ShieldAlert}>
    <Link className="auth-submit auth-info-action" to="/login" onClick={logout}>Sign in again <ArrowRight size={16} /></Link>
  </AuthFrame>;
}
