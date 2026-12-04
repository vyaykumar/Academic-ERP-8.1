import { useEffect, useState } from "react";

const EMPTY_HR = () => ({
  firstName: "",
  lastName: "",
  email: "",
  contactNumber: "",
});

export function OrganisationFormModal({ initialValue, onClose, onSave, saving, error, fieldErrors }) {
  const isEditing = Boolean(initialValue?.id);
  const [name, setName] = useState("");
  const [address, setAddress] = useState("");
  const [hrContacts, setHrContacts] = useState([EMPTY_HR()]);

  useEffect(() => {
    if (initialValue) {
      setName(initialValue.name || "");
      setAddress(initialValue.address || "");
      setHrContacts(
        initialValue.hrContacts?.length
          ? initialValue.hrContacts.map((hr) => ({
              firstName: hr.firstName || "",
              lastName: hr.lastName || "",
              email: hr.email || "",
              contactNumber: hr.contactNumber || "",
            }))
          : [EMPTY_HR()]
      );
    } else {
      setName("");
      setAddress("");
      setHrContacts([EMPTY_HR()]);
    }
  }, [initialValue]);

  function updateHr(index, key, value) {
    setHrContacts((prev) =>
      prev.map((item, idx) => (idx === index ? { ...item, [key]: value } : item))
    );
  }

  function addHrRow() {
    setHrContacts((prev) => [...prev, EMPTY_HR()]);
  }

  function removeHrRow(index) {
    if (hrContacts.length <= 1) return;
    setHrContacts((prev) => prev.filter((_, idx) => idx !== index));
  }

  function handleSubmit(event) {
    event.preventDefault();
    onSave({
      name: name.trim(),
      address: address.trim(),
      hrContacts: hrContacts.map((hr) => ({
        firstName: hr.firstName.trim(),
        lastName: hr.lastName.trim(),
        email: hr.email.trim(),
        contactNumber: hr.contactNumber.trim(),
      })),
    });
  }

  return (
    <div className="modal-backdrop" role="dialog" aria-modal="true">
      <div className="modal-card">
        <div className="modal-header">
          <div>
            <div className="eyebrow">{isEditing ? "Modify Partner" : "New Registration"}</div>
            <h2>{isEditing ? `Edit ${initialValue.name}` : "Register Organisation"}</h2>
          </div>
          <button type="button" className="icon-btn" onClick={onClose} aria-label="Close modal">
            &times;
          </button>
        </div>

        {error && (
          <div className="alert error" role="alert">
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit} className="org-form">
          <div className="field-group">
            <label htmlFor="org-name">Organisation Name *</label>
            <input
              id="org-name"
              type="text"
              value={name}
              onChange={(e) => setName(e.target.value)}
              placeholder="e.g., Polaris Quantum Labs"
              required
            />
            {fieldErrors?.name && <span className="field-error">{fieldErrors.name}</span>}
          </div>

          <div className="field-group">
            <label htmlFor="org-address">Office Address *</label>
            <textarea
              id="org-address"
              rows={2}
              value={address}
              onChange={(e) => setAddress(e.target.value)}
              placeholder="Street, Area, City, PIN"
              required
            />
            {fieldErrors?.address && <span className="field-error">{fieldErrors.address}</span>}
          </div>

          <div className="hr-section-header">
            <h3>HR Contacts *</h3>
            <button type="button" className="btn small secondary" onClick={addHrRow}>
              + Add HR Contact
            </button>
          </div>
          {fieldErrors?.hrContacts && <span className="field-error">{fieldErrors.hrContacts}</span>}

          <div className="hr-rows">
            {hrContacts.map((hr, idx) => (
              <div key={idx} className="hr-card">
                <div className="hr-card-head">
                  <span>Contact #{idx + 1}</span>
                  {hrContacts.length > 1 && (
                    <button
                      type="button"
                      className="link-danger"
                      onClick={() => removeHrRow(idx)}
                    >
                      Remove
                    </button>
                  )}
                </div>

                <div className="grid-two">
                  <div className="field-group">
                    <label>First Name *</label>
                    <input
                      type="text"
                      value={hr.firstName}
                      onChange={(e) => updateHr(idx, "firstName", e.target.value)}
                      required
                    />
                    {fieldErrors?.[`hrContacts[${idx}].firstName`] && (
                      <span className="field-error">
                        {fieldErrors[`hrContacts[${idx}].firstName`]}
                      </span>
                    )}
                  </div>

                  <div className="field-group">
                    <label>Last Name</label>
                    <input
                      type="text"
                      value={hr.lastName}
                      onChange={(e) => updateHr(idx, "lastName", e.target.value)}
                    />
                  </div>

                  <div className="field-group">
                    <label>Email *</label>
                    <input
                      type="email"
                      value={hr.email}
                      onChange={(e) => updateHr(idx, "email", e.target.value)}
                      required
                    />
                    {fieldErrors?.[`hrContacts[${idx}].email`] && (
                      <span className="field-error">
                        {fieldErrors[`hrContacts[${idx}].email`]}
                      </span>
                    )}
                  </div>

                  <div className="field-group">
                    <label>Contact Number</label>
                    <input
                      type="text"
                      value={hr.contactNumber}
                      onChange={(e) => updateHr(idx, "contactNumber", e.target.value)}
                      placeholder="+91-98450-12345"
                    />
                    {fieldErrors?.[`hrContacts[${idx}].contactNumber`] && (
                      <span className="field-error">
                        {fieldErrors[`hrContacts[${idx}].contactNumber`]}
                      </span>
                    )}
                  </div>
                </div>
              </div>
            ))}
          </div>

          <div className="modal-actions">
            <button type="button" className="btn secondary" onClick={onClose} disabled={saving}>
              Cancel
            </button>
            <button type="submit" className="btn primary" disabled={saving}>
              {saving ? "Saving..." : isEditing ? "Save Changes" : "Register Organisation"}
            </button>
          </div>
        </form>
      </div>
    </div>
  );
}
