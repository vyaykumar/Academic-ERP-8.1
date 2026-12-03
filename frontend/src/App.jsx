import { AuthProvider, useAuth } from "./auth/AuthContext";
import { LoginPage } from "./pages/LoginPage";
import { OrganisationsPage } from "./pages/OrganisationsPage";

function AppContent() {
  const { token, user, bootstrapping } = useAuth();

  if (bootstrapping) {
    return <div className="loading-screen">Checking authentication session...</div>;
  }

  return token && user ? <OrganisationsPage /> : <LoginPage />;
}

export default function App() {
  return (
    <AuthProvider>
      <AppContent />
    </AuthProvider>
  );
}
