import { useEffect, useRef, useState } from "react";

export function GoogleSignInButton({ clientId, onCredential, disabled }) {
  const containerRef = useRef(null);
  const [gsiReady, setGsiReady] = useState(false);

  const effectiveClientId =
    (import.meta.env?.VITE_GOOGLE_CLIENT_ID || "").trim() || (clientId || "").trim();

  useEffect(() => {
    if (!effectiveClientId) {
      return;
    }

    let cancelled = false;
    let attempts = 0;

    function tryRender() {
      if (cancelled) return;
      if (window.google?.accounts?.id && containerRef.current) {
        window.google.accounts.id.initialize({
          client_id: effectiveClientId,
          callback: (response) => {
            if (response?.credential && !disabled) {
              onCredential(response.credential);
            }
          },
        });
        containerRef.current.innerHTML = "";
        window.google.accounts.id.renderButton(containerRef.current, {
          theme: "outline",
          size: "large",
          width: 320,
          text: "signin_with",
        });
        setGsiReady(true);
        return;
      }
      if (attempts < 20) {
        attempts += 1;
        setTimeout(tryRender, 200);
      }
    }

    tryRender();
    return () => {
      cancelled = true;
    };
  }, [effectiveClientId, disabled, onCredential]);

  if (!effectiveClientId) {
    return (
      <div className="info-box">
        <strong>Google OAuth skipped for local setup</strong>
        <p>
          Configure <code>GOOGLE_CLIENT_ID</code> and <code>VITE_GOOGLE_CLIENT_ID</code> in{" "}
          <code>.env</code> whenever you are ready to enable Google Sign-In.
        </p>
      </div>
    );
  }

  return (
    <div className="google-btn-wrap">
      <div ref={containerRef} />
      {!gsiReady && <span className="muted-text">Loading Google Sign-In...</span>}
    </div>
  );
}
