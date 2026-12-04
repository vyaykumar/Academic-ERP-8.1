import { useEffect, useState } from "react";
import { ApiClientError, api } from "../api/client";
import { useAuth } from "../auth/AuthContext";
import { OrganisationFormModal } from "../components/OrganisationFormModal";

export function OrganisationsPage() {
  const { user, token, logout } = useAuth();
  const isAdmin = user?.role === "ADMIN";

  const [organisations, setOrganisations] = useState([]);
  const [searchInput, setSearchInput] = useState("");
  const [activeQuery, setActiveQuery] = useState("");
  const [loading, setLoading] = useState(true);
  const [pageError, setPageError] = useState("");
  const [bannerSuccess, setBannerSuccess] = useState("");

  const [modalOpen, setModalOpen] = useState(false);
  const [editingOrg, setEditingOrg] = useState(null);
  const [saving, setSaving] = useState(false);
  const [formError, setFormError] = useState("");
  const [fieldErrors, setFieldErrors] = useState({});
  const [confirmDeleteId, setConfirmDeleteId] = useState(null);

  async function loadOrganisations(query) {
    setLoading(true);
    setPageError("");
    try {
      const data = await api.listOrganisations(query, token);
      setOrganisations(data || []);
    } catch (err) {
      if (err instanceof ApiClientError && err.status === 401) {
        logout();
        return;
      }
      setPageError(err.message || "Failed to load organisations");
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadOrganisations(activeQuery);
  }, [activeQuery]);

  function handleSearchSubmit(event) {
    event.preventDefault();
    setBannerSuccess("");
    setActiveQuery(searchInput.trim());
  }

  function handleClearSearch() {
    setSearchInput("");
    setActiveQuery("");
    setBannerSuccess("");
  }

  function openCreateModal() {
    setEditingOrg(null);
    setFormError("");
    setFieldErrors({});
    setModalOpen(true);
  }

  function openEditModal(org) {
    setEditingOrg(org);
    setFormError("");
    setFieldErrors({});
    setModalOpen(true);
  }

  async function handleSave(payload) {
    setSaving(true);
    setFormError("");
    setFieldErrors({});
    try {
      if (editingOrg?.id) {
        await api.updateOrganisation(editingOrg.id, payload, token);
        setBannerSuccess(`Updated "${payload.name}"`);
      } else {
        await api.createOrganisation(payload, token);
        setBannerSuccess(`Registered "${payload.name}"`);
      }
      setModalOpen(false);
      await loadOrganisations(activeQuery);
    } catch (err) {
      if (err instanceof ApiClientError) {
        if (err.status === 401) {
          logout();
          return;
        }
        setFormError(err.message);
        setFieldErrors(err.fieldErrors || {});
      } else {
        setFormError(err.message || "Save failed");
      }
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(org) {
    setPageError("");
    setBannerSuccess("");
    try {
      await api.deleteOrganisation(org.id, token);
      setConfirmDeleteId(null);
      setBannerSuccess(`Deleted "${org.name}" and its HR contacts`);
      await loadOrganisations(activeQuery);
    } catch (err) {
      if (err instanceof ApiClientError && err.status === 401) {
        logout();
        return;
      }
      setPageError(err.message || "Delete failed");
      setConfirmDeleteId(null);
    }
  }

  async function handleVerifyRbacGuard() {
    setPageError("");
    setBannerSuccess("");
    try {
      await api.createOrganisation(
        {
          name: "RBAC Guard Probe",
          address: "Bengaluru",
          hrContacts: [{ firstName: "Test", lastName: "HR", email: "probe@example.com" }],
        },
        token
      );
      setBannerSuccess("Unexpectedly permitted — check backend role config.");
    } catch (err) {
      setPageError(`HTTP ${err.status || 403}: ${err.message}`);
    }
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div>
          <div className="eyebrow">Academic ERP &bull; Use Case 8.1</div>
          <h1>Outreach Partner Organisations</h1>
        </div>

        <div className="user-bar">
          <div className="user-meta">
            <span className="user-name">{user?.fullName}</span>
            <span className="user-sub">
              {user?.email} &bull; {user?.department || "External"}
            </span>
          </div>
          <span className={`role-badge ${isAdmin ? "admin" : "viewer"}`}>{user?.role}</span>
          <button type="button" className="btn secondary small" onClick={logout}>
            Switch Account
          </button>
        </div>
      </header>

      <main className="main-content">
        {!isAdmin && (
          <div className="alert info rbac-banner">
            <div>
              <strong>View-Only Mode ({user?.role})</strong>
              <p>
                Signed in outside Outreach Admin privileges. Viewing and searching are enabled,
                while Create/Edit/Delete mutations are enforced with HTTP 403 on the server.
              </p>
            </div>
            <button
              type="button"
              className="btn secondary small"
              onClick={handleVerifyRbacGuard}
            >
              Test 403 Write Guard
            </button>
          </div>
        )}

        {pageError && (
          <div className="alert error" role="alert">
            {pageError}
          </div>
        )}

        {bannerSuccess && (
          <div className="alert success" role="status">
            {bannerSuccess}
          </div>
        )}

        <section className="toolbar">
          <form className="search-form" onSubmit={handleSearchSubmit}>
            <input
              type="search"
              value={searchInput}
              onChange={(e) => setSearchInput(e.target.value)}
              placeholder="Search by organisation name, address, HR name, or HR email..."
              aria-label="Search organisations"
            />
            <button type="submit" className="btn secondary">
              Search
            </button>
            {activeQuery && (
              <button type="button" className="btn ghost" onClick={handleClearSearch}>
                Clear
              </button>
            )}
          </form>

          {isAdmin && (
            <button type="button" className="btn primary" onClick={openCreateModal}>
              + Register Organisation
            </button>
          )}
        </section>

        <section className="summary-strip">
          <span>
            Showing <strong>{organisations.length}</strong>{" "}
            {organisations.length === 1 ? "organisation" : "organisations"}
            {activeQuery ? ` matching "${activeQuery}"` : ""}
          </span>
          <button
            type="button"
            className="link-btn"
            onClick={() => loadOrganisations(activeQuery)}
            disabled={loading}
          >
            Refresh
          </button>
        </section>

        {loading ? (
          <div className="empty-state">Loading organisations...</div>
        ) : organisations.length === 0 ? (
          <div className="empty-state">
            <p>No organisations found{activeQuery ? ` for "${activeQuery}"` : ""}.</p>
            {isAdmin && !activeQuery && (
              <button type="button" className="btn primary" onClick={openCreateModal}>
                Register First Organisation
              </button>
            )}
          </div>
        ) : (
          <div className="org-grid">
            {organisations.map((org) => (
              <article key={org.id} className="org-card">
                <div className="org-card-header">
                  <div>
                    <span className="org-id">ORG #{org.id}</span>
                    <h2>{org.name}</h2>
                    <p className="org-address">{org.address}</p>
                  </div>

                  {isAdmin && (
                    <div className="card-actions">
                      <button
                        type="button"
                        className="btn secondary small"
                        onClick={() => openEditModal(org)}
                      >
                        Edit
                      </button>

                      {confirmDeleteId === org.id ? (
                        <>
                          <button
                            type="button"
                            className="btn danger small"
                            onClick={() => handleDelete(org)}
                          >
                            Confirm Delete
                          </button>
                          <button
                            type="button"
                            className="btn ghost small"
                            onClick={() => setConfirmDeleteId(null)}
                          >
                            Cancel
                          </button>
                        </>
                      ) : (
                        <button
                          type="button"
                          className="btn danger-outline small"
                          onClick={() => setConfirmDeleteId(org.id)}
                        >
                          Delete
                        </button>
                      )}
                    </div>
                  )}
                </div>

                <div className="hr-list">
                  <h3>HR Contacts ({org.hrContacts?.length || 0})</h3>
                  {org.hrContacts?.length ? (
                    <ul>
                      {org.hrContacts.map((hr) => (
                        <li key={hr.id || hr.email} className="hr-item">
                          <div className="hr-person">
                            <strong>
                              {hr.firstName} {hr.lastName || ""}
                            </strong>
                            <span>{hr.email}</span>
                          </div>
                          <span className="hr-phone">{hr.contactNumber || "No phone"}</span>
                        </li>
                      ))}
                    </ul>
                  ) : (
                    <p className="muted-text">No HR contacts listed.</p>
                  )}
                </div>
              </article>
            ))}
          </div>
        )}
      </main>

      {modalOpen && (
        <OrganisationFormModal
          initialValue={editingOrg}
          onClose={() => setModalOpen(false)}
          onSave={handleSave}
          saving={saving}
          error={formError}
          fieldErrors={fieldErrors}
        />
      )}
    </div>
  );
}
