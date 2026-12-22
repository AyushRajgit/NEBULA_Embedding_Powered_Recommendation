import { useEffect, useRef, useState } from 'react';
import { LoaderCircle } from 'lucide-react';

let googleScriptPromise;

function loadGoogleIdentityServices() {
  if (window.google?.accounts?.id) return Promise.resolve();
  if (!googleScriptPromise) {
    googleScriptPromise = new Promise((resolve, reject) => {
      const existingScript = document.querySelector('script[data-google-identity-services]');
      const script = existingScript || document.createElement('script');
      script.src = 'https://accounts.google.com/gsi/client';
      script.async = true;
      script.defer = true;
      script.dataset.googleIdentityServices = 'true';
      script.onload = resolve;
      script.onerror = () => reject(new Error('Google sign-in could not be loaded. Check your connection and try again.'));
      if (!existingScript) document.head.appendChild(script);
    });
  }
  return googleScriptPromise;
}

export default function GoogleSignInButton({ clientId, onCredential, disabled }) {
  const mountRef = useRef(null);
  const [loadError, setLoadError] = useState('');

  useEffect(() => {
    if (!clientId || !mountRef.current) return undefined;
    let active = true;
    loadGoogleIdentityServices()
      .then(() => {
        if (!active || !mountRef.current) return;
        window.google.accounts.id.initialize({
          client_id: clientId,
          callback: ({ credential }) => {
            if (credential) onCredential(credential);
          },
        });
        window.google.accounts.id.renderButton(mountRef.current, {
          type: 'standard',
          theme: 'filled_black',
          size: 'large',
          text: 'continue_with',
          shape: 'rect',
          logo_alignment: 'left',
          width: Math.min(mountRef.current.clientWidth || 380, 400),
        });
      })
      .catch((error) => active && setLoadError(error.message));
    return () => { active = false; };
  }, [clientId, onCredential]);

  if (!clientId) {
    return <p className="auth-integration-note" role="status">Google sign-in needs VITE_GOOGLE_CLIENT_ID configured for this frontend.</p>;
  }

  return <div className="auth-google-control">
    <div ref={mountRef} className={disabled ? 'auth-google-control--disabled' : ''} aria-label="Continue with Google" />
    {disabled && <div className="auth-google-control-overlay" role="status"><LoaderCircle className="auth-spin" size={16} /> Signing in with Google…</div>}
    {loadError && <p className="auth-integration-note" role="alert">{loadError}</p>}
  </div>;
}
