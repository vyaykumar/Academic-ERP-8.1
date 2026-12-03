import { createContext, useContext, useEffect, useState } from "react";
import { api } from "../api/client";

const STORAGE_KEY = "esd_orgreg_session";
const AuthContext = createContext(null);

function readStoredSession() {
  try {
    const raw = sessionStorage.getItem(STORAGE_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
}

export function AuthProvider({ children }) {
  const stored = readStoredSession();
  const [token, setToken] = useState(stored?.token || "");
  const [user, setUser] = useState(stored?.user || null);
  const [authConfig, setAuthConfig] = useState({
    googleEnabled: false,
    googleClientId: "",
    devLoginEnabled: true,
  });
  const [bootstrapping, setBootstrapping] = useState(true);
  const [authError, setAuthError] = useState("");

  useEffect(() => {
    let active = true;

    async function init() {
      try {
        const cfg = await api.getAuthConfig();
        if (active && cfg) {
          setAuthConfig(cfg);
        }
      } catch {
        // Keep defaults if config fetch fails temporarily
      }

      if (token) {
        try {
          const me = await api.getCurrentUser(token);
          if (active) {
            setUser(me);
            sessionStorage.setItem(STORAGE_KEY, JSON.stringify({ token, user: me }));
          }
        } catch {
          if (active) {
            sessionStorage.removeItem(STORAGE_KEY);
            setToken("");
            setUser(null);
          }
        }
      }

      if (active) {
        setBootstrapping(false);
      }
    }

    init();
    return () => {
      active = false;
    };
  }, []);

  function applySession(authResponse) {
    setToken(authResponse.accessToken);
    setUser(authResponse.user);
    setAuthError("");
    sessionStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({ token: authResponse.accessToken, user: authResponse.user })
    );
  }

  async function loginWithDev(email) {
    setAuthError("");
    try {
      const result = await api.loginDev(email);
      applySession(result);
    } catch (err) {
      setAuthError(err.message || "Sign-in failed");
    }
  }

  async function loginWithGoogleToken(idToken) {
    setAuthError("");
    try {
      const result = await api.loginGoogle(idToken);
      applySession(result);
    } catch (err) {
      setAuthError(err.message || "Google sign-in failed");
    }
  }

  function logout() {
    sessionStorage.removeItem(STORAGE_KEY);
    setToken("");
    setUser(null);
    setAuthError("");
  }

  return (
    <AuthContext.Provider
      value={{
        token,
        user,
        authConfig,
        bootstrapping,
        authError,
        clearAuthError: () => setAuthError(""),
        loginWithDev,
        loginWithGoogleToken,
        logout,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error("useAuth must be used inside AuthProvider");
  }
  return ctx;
}
