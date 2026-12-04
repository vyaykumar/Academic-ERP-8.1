# Academic ERP — Use Case 8.1: Organisation Registration (`MT2026114`)

Self-contained full-stack implementation of **ESD Mini Project Use Case 8.1**:
> *Allow an employee of the Outreach department to sign in, then register a new partner organisation along with its HR contact details and address, and view, search, modify, and delete records.*

## Project Structure

- `db/` — MySQL 8.0 DDL & seed scripts (`create_org.sql`, `alter_org.sql`, `insert_org.sql`)
- `docs/` — [ESD_8_1_Database_Design.pdf](docs/ESD_8_1_Database_Design.pdf) (Deliverable #2: UML class diagram, OR-mapping, and SQL scripts)
- `backend/` — Spring Boot 3.3.5 + Java 17 layered REST API (`Controller -> Service -> Repository -> Entity`) with JWT + RBAC + Google OAuth verifier
- `frontend/` — React 18 + Vite 5 UI with role-aware controls and structured error feedback
- `.env.example` — Environment template (H2/MySQL profiles, JWT, RBAC, and optional Google OAuth keys)

---

## 1. Quickstart (Zero-Setup Local Demo — H2 + Quick Dev Login)

Google OAuth is pre-wired in code and **safely skipped** when `GOOGLE_CLIENT_ID` is blank (`APP_AUTH_DEV_LOGIN_ENABLED=true`).

### Terminal 1 — Backend (`http://localhost:8080`)
```powershell
cd d:\Code\MultiArch\HomeLab\esd-project\backend
$env:JAVA_HOME = 'C:\Users\VijayKumar\.jdks\corretto-17.0.20.1'
& 'C:\Users\VijayKumar\.m2\wrapper\dists\apache-maven-3.9.11-bin\6mqf5t809d9geo83kj4ttckcbc\apache-maven-3.9.11\bin\mvn.cmd' spring-boot:run
```
Swagger / OpenAPI UI: `http://localhost:8080/swagger-ui.html`

### Terminal 2 — Frontend (`http://localhost:5173`)
```powershell
cd d:\Code\MultiArch\HomeLab\esd-project\frontend
bun install
bun run dev
```
Open `http://localhost:5173` and test both seeded accounts:
- **Outreach Admin (`ADMIN`)**: `outreach.admin@iiitb.ac.in` — Department `Outreach` (full Create, View, Search, Edit, Delete)
- **Normal Viewer (`USER`)**: `user.viewer@iiitb.ac.in` — Department `Academics` (View & Search only; writes return `403 Forbidden`)

---

## 2. Switching to MySQL 8.0

1. Load the schema & seed data in order:
   ```sql
   SOURCE db/create_org.sql;
   SOURCE db/alter_org.sql;
   SOURCE db/insert_org.sql;
   ```
2. Set environment variables before launching the backend:
   ```powershell
   $env:SPRING_PROFILES_ACTIVE = "mysql"
   $env:DB_URL = "jdbc:mysql://localhost:3306/academic_erp_org?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC"
   $env:DB_USERNAME = "root"
   $env:DB_PASSWORD = "your-mysql-password"
   ```

---

## 3. Enabling Google OAuth Later (No Code Changes Needed)

1. In Google Cloud Console, create an **OAuth Client ID (Web application)** with Authorized JavaScript Origin `http://localhost:5173`.
2. Export the Client ID and optionally disable dev quick-login:
   ```powershell
   $env:GOOGLE_CLIENT_ID = "<your-client-id>.apps.googleusercontent.com"
   $env:VITE_GOOGLE_CLIENT_ID = "<your-client-id>.apps.googleusercontent.com"
   $env:ADMIN_EMAILS = "outreach.admin@iiitb.ac.in,your.google@iiitb.ac.in"
   $env:APP_AUTH_DEV_LOGIN_ENABLED = "false"
   ```
3. Restart backend & frontend. Google ID tokens are verified against Google's JWK set (`GOOGLE_JWK_SET_URI`) on `POST /api/auth/google`, and signed-in users are assigned `ADMIN` if their email is in `ADMIN_EMAILS` or linked to an employee in `OUTREACH_DEPARTMENT_NAME`, else `USER`.

---

## 4. Viva Quick Reference (Where to Change What)

| Requested Change | File(s) to Modify |
| --- | --- |
| Add/modify an Organisation or HR column | `entity/Organisation.java` or `entity/OrganisationHr.java`, DTOs (`OrganisationRequest.java`, `OrganisationResponse.java`), `service/OrganisationService.java`, `db/create_org.sql`, and `frontend/src/components/OrganisationFormModal.jsx` |
| Change search behaviour | `repository/OrganisationRepository.java` (`searchByKeyword` JPQL query) |
| Change validation rules or HTTP error codes | DTO annotations (`@NotBlank`, `@Email`, `@NotEmpty`) + `exception/ApiExceptionHandler.java` |
| Change role permissions / which department has `ADMIN` | `security/SecurityConfig.java` (`hasRole("ADMIN")`), `service/AuthService.java` (`resolveRole`), and `OUTREACH_DEPARTMENT_NAME` / `ADMIN_EMAILS` env vars |
| Enable or swap OAuth / JWT TTL | `.env.example`, `security/GoogleJwkTokenVerifier.java`, `security/JwtService.java` |
