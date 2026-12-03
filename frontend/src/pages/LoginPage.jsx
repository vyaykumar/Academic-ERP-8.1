import { useState } from "react";
import { useAuth } from "../auth/AuthContext";
import { GoogleSignInButton } from "../auth/GoogleSignInButton";

export function LoginPage() {
  const { authConfig, authError, loginWithDev, loginWithGoogleToken } = useAuth();
  const [submitting, setSubmitting] = useState(false);

  async function handleDevSignIn(email) {
    setSubmitting(true);
    try {
      await loginWithDev(email);
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="login-shell">
      <div className="login-card">
        <div className="eyebrow">Academic ERP &bull; Use Case 8.1</div>
        <h1>Organisation Registration Portal</h1>
        <p className="subtitle">
          Outreach Department staff can register, search, modify, and remove partner
          organisations and their HR contacts.
        </p>

        {authError && (
          <div className="alert error" role="alert">
            {authError}
          </div>
        )}

        <section className="auth-section">
          <h2>Google OAuth Sign-In</h2>
          <GoogleSignInButton
            clientId={authConfig.googleClientId}
            onCredential={loginWithGoogleToken}
            disabled={submitting}
          />
        </section>

        {authConfig.devLoginEnabled && (
          <section className="auth-section dev-section">
            <div className="divider">
              <span>Quick Dev Login (APP_AUTH_DEV_LOGIN_ENABLED=true)</span>
            </div>
            <div className="dev-login-grid">
              <button
                type="button"
                className="btn primary"
                disabled={submitting}
                onClick={() => handleDevSignIn("outreach.admin@iiitb.ac.in")}
              >
                <span className="btn-title">Sign in as Outreach Admin</span>
                <span className="btn-meta">outreach.admin@iiitb.ac.in &bull; Role: ADMIN</span>
              </button>

              <button
                type="button"
                className="btn secondary"
                disabled={submitting}
                onClick={() => handleDevSignIn("user.viewer@iiitb.ac.in")}
              >
                <span className="btn-title">Sign in as Normal User</span>
                <span className="btn-meta">user.viewer@iiitb.ac.in &bull; Role: USER (View Only)</span>
              </button>
            </div>
          </section>
        )}
      </div>
    </div>
  );
}
