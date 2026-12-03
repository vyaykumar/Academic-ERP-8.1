const API_BASE = (import.meta.env?.VITE_API_BASE_URL || "/api").replace(/\/$/, "");

export class ApiClientError extends Error {
  constructor(status, message, fieldErrors = {}) {
    super(message || `Request failed with status ${status}`);
    this.name = "ApiClientError";
    this.status = status;
    this.fieldErrors = fieldErrors || {};
  }
}

export async function apiRequest(path, { method = "GET", body, token, fetchImpl = fetch } = {}) {
  const headers = {};
  if (body !== undefined) {
    headers["Content-Type"] = "application/json";
  }
  if (token) {
    headers.Authorization = `Bearer ${token}`;
  }

  const response = await fetchImpl(`${API_BASE}${path}`, {
    method,
    headers,
    body: body !== undefined ? JSON.stringify(body) : undefined,
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  let payload = null;
  if (text) {
    try {
      payload = JSON.parse(text);
    } catch {
      payload = { message: text };
    }
  }

  if (!response.ok) {
    throw new ApiClientError(
      response.status,
      payload?.message || payload?.error || `HTTP ${response.status}`,
      payload?.fieldErrors || {}
    );
  }

  return payload;
}

export const api = {
  getAuthConfig: () => apiRequest("/auth/config"),
  loginDev: (email) => apiRequest("/auth/dev-login", { method: "POST", body: { email } }),
  loginGoogle: (idToken) => apiRequest("/auth/google", { method: "POST", body: { idToken } }),
  getCurrentUser: (token) => apiRequest("/users/me", { token }),
  listOrganisations: (query, token) => {
    const qs = query && query.trim() ? `?q=${encodeURIComponent(query.trim())}` : "";
    return apiRequest(`/organisations${qs}`, { token });
  },
  createOrganisation: (payload, token) =>
    apiRequest("/organisations", { method: "POST", body: payload, token }),
  updateOrganisation: (id, payload, token) =>
    apiRequest(`/organisations/${id}`, { method: "PUT", body: payload, token }),
  deleteOrganisation: (id, token) =>
    apiRequest(`/organisations/${id}`, { method: "DELETE", token }),
};
