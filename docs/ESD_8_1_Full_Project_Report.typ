#set document(
  title: "Academic ERP (Use Case 8.1) â€” Organisation Registration",
  author: "MT2026114",
)

#set page(
  paper: "a4",
  margin: (x: 20mm, y: 20mm),
  numbering: "1 / 1",
  header: context {
    if counter(page).get().first() > 1 [
      #set text(size: 8.5pt, fill: luma(110))
      #grid(
        columns: (1fr, 1fr),
        align(left)[CSE 513B: Enterprise Software Development â€” Use Case 8.1],
        align(right)[MT2026114],
      )
      #line(length: 100%, stroke: 0.4pt + luma(210))
    ]
  },
)

#set text(font: ("Libertinus Serif", "Linux Libertine", "New Computer Modern"), size: 10.5pt, fill: rgb("#0f172a"))
#set par(justify: true, leading: 0.62em)
#set heading(numbering: "1.1")

#show heading.where(level: 1): it => {
  v(0.7em)
  text(size: 13.5pt, weight: "bold", fill: rgb("#1e3a8a"), it)
  v(0.25em)
  line(length: 100%, stroke: 0.8pt + rgb("#dbeafe"))
  v(0.35em)
}

#show heading.where(level: 2): it => {
  v(0.55em)
  text(size: 11.2pt, weight: "bold", fill: rgb("#1e40af"), it)
  v(0.2em)
}

#let callout(title, body, bg: rgb("#eff6ff"), border: rgb("#3b82f6")) = block(
  width: 100%,
  fill: bg,
  stroke: (left: 3pt + border),
  inset: 10pt,
  radius: 4pt,
)[
  #text(weight: "bold", fill: rgb("#1e3a8a"), title)
  #v(0.2em)
  #body
]

#let shot(path, caption_text, w: 88%) = figure(
  box(stroke: 0.5pt + luma(210), radius: 4pt, clip: true)[#image(path, width: w)],
  caption: text(size: 9pt, fill: luma(80), caption_text),
  placement: none,
)

// ============================================================================
// Title Block
// ============================================================================
#align(center)[
  #v(0.6cm)
  #text(size: 10pt, weight: "bold", tracking: 0.08em, fill: rgb("#1d4ed8"))[
    CSE 513B â€” ENTERPRISE SOFTWARE DEVELOPMENT MINI PROJECT
  ]
  #v(0.35cm)
  #text(size: 21pt, weight: "bold", fill: rgb("#0f172a"))[
    Academic ERP: Use Case 8.1 \
    Organisation Registration
  ]
  #v(0.45cm)
  #block(
    width: 90%,
    fill: rgb("#f8fafc"),
    stroke: 0.7pt + rgb("#cbd5e1"),
    radius: 6pt,
    inset: 12pt,
  )[
    #grid(
      columns: (auto, 1fr),
      gutter: 8pt,
      align: left,
      [*Assigned Topic:*], [8.1 â€” Organisation Registration (Alumni & Placement Module)],
      [*Roll Number:*], [`MT2026114`],
      [*GitHub Repository:*], [#link("https://github.com/vyaykumar/Academic-ERP-8.1")[`https://github.com/vyaykumar/Academic-ERP-8.1`]],
      [*Database Report PDF:*], [`docs/ESD_8_1_Database_Design.pdf` (included in repository & Section 4)],
    )
  ]
]

#v(0.4cm)
#outline(depth: 2, indent: auto)
#pagebreak()

// ============================================================================
= Introduction & Problem Statement

== Problem Statement
In the Academic ERP system, placement and alumni workflows depend on an accurate directory of partner organisations and their HR points of contact. *Use Case 8.1 (Organisation Registration)* requires:
- Authenticating employees of the *Outreach* department (with Role-Based Access Control separating `ADMIN` privileges from read-only `USER` accounts).
- Registering a new partner organisation along with its office address and one or more HR contacts (`first_name`, `last_name`, `email`, `contact_number`).
- Viewing, searching, modifying, and deleting organisation records cleanly, including cascading cleanup of child HR contacts on deletion.
- Enforcing strict input validation and structured error handling so expected client or domain errors return meaningful `4xx` JSON responses instead of unhandled `500` server errors.

== Implemented Solution Overview
The project is structured as a three-tier web application inside a self-contained repository (`esd-project/`):
1. *Frontend (`frontend/`):* React 18 + Vite 5 single-page application integrating Google Identity Services (OAuth 2.0 ID tokens), role-aware UI controls, live search, and dynamic multi-HR forms with inline field-level error rendering.
2. *Backend (`backend/`):* Spring Boot 3.3.5 layered REST API (`Controller -> Service -> Repository -> Entity`) secured by stateless HS256 JWTs, Google JWK signature verification, Jakarta Bean Validation, and centralized `@RestControllerAdvice` exception handling.
3. *Database (`db/`):* 3NF relational schema implemented across split DDL/constraint/seed SQL scripts (`create_org.sql`, `alter_org.sql`, `insert_org.sql`), supporting both zero-setup in-memory H2 mode and MySQL 8.0 via Spring profiles and `.env` configuration.

// ============================================================================
= Technologies Used

#table(
  columns: (1.2fr, 1.5fr, 2.5fr),
  inset: 7pt,
  stroke: 0.5pt + rgb("#cbd5e1"),
  fill: (_, y) => if y == 0 { rgb("#1e3a8a") } else if calc.odd(y) { rgb("#f8fafc") } else { white },
  table.header(
    text(fill: white, weight: "bold")[Layer],
    text(fill: white, weight: "bold")[Technology / Library],
    text(fill: white, weight: "bold")[Role in Application],
  ),
  [Backend Core], [Java 17, Spring Boot 3.3.5], [Embedded Tomcat REST server, dependency injection, profile-based config],
  [Persistence], [Spring Data JPA, Hibernate 6.5], [ORM mapping, JPQL keyword search, `@Transactional` boundaries],
  [Security & Auth], [Spring Security 6, JJWT 0.12.6], [Stateless JWT authentication, RBAC (`ADMIN` / `USER`), Google RS256 JWK verification],
  [Validation & Docs], [Jakarta Validation, Springdoc OpenAPI 2.6], [DTO request validation (`@Valid`) and interactive Swagger UI (`/swagger-ui.html`)],
  [Database], [H2 (MySQL mode) & MySQL 8.0], [In-memory demo/test DB (`h2` profile) and production relational schema (`mysql` profile)],
  [Frontend], [React 18.3, Vite 5.4, Google GIS], [Component UI, dev proxy (`/api` -> `:8080`), Google Sign-In widget],
  [Testing & Tooling], [JUnit 5, MockMvc, Bun Test], [8 backend integration tests, 3 frontend API client unit tests],
)

// ============================================================================
= Features & Modules Implemented

== Backend Layered Architecture (`edu.iiitb.esd.orgreg`)
- *`entity/` (`Department`, `Employee`, `UserAccount`, `Role`, `Organisation`, `OrganisationHr`):* Models only the classes needed for Use Case 8.1 and RBAC. `Organisation` owns `OrganisationHr` via `@OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)`.
- *`repository/` (`OrganisationRepository`, `UserAccountRepository`, `EmployeeRepository`, `DepartmentRepository`):* Spring Data JPA interfaces including `searchByKeyword(@Param("q"))`, which searches across organisation name, address, HR first name, HR last name, and HR email.
- *`dto/`:* Immutable Java `record` contracts (`OrganisationRequest`, `OrganisationHrRequest`, `OrganisationResponse`, `OrganisationHrResponse`, `AuthConfigResponse`, `AuthTokenResponse`, `UserResponse`, `ApiError`) decoupling API payloads from JPA entities.
- *`service/` (`OrganisationService`, `AuthService`):* Enforces transactional integrity, input trimming/normalization, case-insensitive duplicate organisation detection, duplicate HR email checks within a payload, and role resolution.
- *`controller/` (`OrganisationController`, `AuthController`):* Thin REST controllers exposing `/api/auth/*`, `/api/users/me`, and `/api/organisations/*`.
- *`security/` (`SecurityConfig`, `JwtService`, `JwtAuthenticationFilter`, `GoogleJwkTokenVerifier`, `AppProperties`):* Stateless security filter chain, CORS policy (`http://localhost:5173`), JWT issuance/parsing, and Google ID token verification.
- *`exception/` (`ApiExceptionHandler` + domain exceptions):* Maps validation, authentication, authorization, missing-resource, and conflict errors to uniform `ApiError` JSON responses.

== Frontend Modules (`frontend/src/`)
- *`api/client.js`:* Centralized `fetch` wrapper (`apiRequest` + `ApiClientError`) injecting `Authorization: Bearer <token>` and parsing structured backend `ApiError` payloads (`status`, `message`, `fieldErrors`).
- *`auth/AuthContext.jsx` & `GoogleSignInButton.jsx`:* Queries `GET /api/auth/config` at boot, manages `sessionStorage` token persistence, validates active sessions via `GET /api/users/me`, and initializes Google Identity Services (`window.google.accounts.id`).
- *`pages/LoginPage.jsx`:* Renders the Google Sign-In flow (and optional dev quick-login when `APP_AUTH_DEV_LOGIN_ENABLED=true`).
- *`pages/OrganisationsPage.jsx` & `components/OrganisationFormModal.jsx`:* Displays user role badge (`ADMIN` vs `USER`), keyword search bar, dynamic multi-HR registration/edit modal, two-step delete confirmation, and a *Test 403 Write Guard* helper for `USER` RBAC demonstration.

// ============================================================================
= Database Design & Report (Deliverable #2)

Full database documentation is maintained in `docs/ESD_8_1_Database_Design.pdf` and summarized below.

== Conceptual Scope & Entity-Relationship Design
Following Deliverable #2(a), only the classes required for Use Case 8.1 and RBAC are modeled (`departments`, `employees`, `users`, `organisations`, `organisation_hr`), intentionally excluding unrelated Academic ERP modules (`Students`, `Courses`, `Hostel`, `Placement`, etc.):
- *`departments` (1) -- employs --> (0..\*) `employees`:* Associates staff with departments (`Outreach`, `Admin`, `Accounts`).
- *`employees` (0..1) <-- maps login -- (0..1) `users`:* Links internal staff records to OAuth login accounts while allowing external Google users (`USER` role) to authenticate without an HR employee row.
- *`organisations` (1) -- has HR contacts --> (1..\*) `organisation_hr`:* Composition relationship; deleting an organisation cascades deletion to all child HR contacts.

== Logical Design (3NF Object-Relational Mapping)
Every table has atomic attributes (1NF), a single-column `BIGINT AUTO_INCREMENT` surrogate primary key (2NF), and zero transitive non-key dependencies (3NF).

#table(
  columns: (1.1fr, 0.9fr, 1.8fr, 1.7fr),
  inset: 6pt,
  stroke: 0.5pt + rgb("#cbd5e1"),
  fill: (_, y) => if y == 0 { rgb("#1e3a8a") } else if calc.odd(y) { rgb("#f8fafc") } else { white },
  table.header(
    text(fill: white, weight: "bold")[Table / Entity],
    text(fill: white, weight: "bold")[Primary Key],
    text(fill: white, weight: "bold")[Columns & Types],
    text(fill: white, weight: "bold")[Constraints & Foreign Keys],
  ),
  [`departments` (`Department`)], [`department_id`], [`name VARCHAR(100)`, `capacity INT`], [`UNIQUE(name)`, `CHECK (capacity > 0)`],
  [`employees` (`Employee`)], [`employee_id`], [`first_name`, `last_name`, `email`, `title`, `photograph_path`], [`UNIQUE(email)`, `FK department_id -> departments` (`ON DELETE RESTRICT`)],
  [`users` (`UserAccount`)], [`id`], [`email`, `full_name`, `role VARCHAR(20)`, `created_at`], [`UNIQUE(email)`, `CHECK (role IN ('ADMIN','USER'))`, `FK employee_id -> employees` (`SET NULL`)],
  [`organisations` (`Organisation`)], [`id`], [`name VARCHAR(150)`, `address VARCHAR(500)`], [`UNIQUE(name)`, `INDEX idx_organisations_name`],
  [`organisation_hr` (`OrganisationHr`)], [`id`], [`first_name`, `last_name`, `email`, `contact_number`], [`FK organisation_id -> organisations(id)` (`ON DELETE CASCADE`), `UNIQUE(organisation_id, email)`],
)

== SQL Implementation Scripts (`db/`)
Database scripts are split cleanly per class guidelines:
1. *`db/create_org.sql`:* Creates schema `academic_erp_org` and all 5 tables without inline foreign keys.
2. *`db/alter_org.sql`:* Applies all `UNIQUE`, `CHECK`, `FOREIGN KEY` constraints (`ON UPDATE CASCADE`, `ON DELETE CASCADE` for HR contacts, `ON DELETE RESTRICT` for employee departments) and search indexes.
3. *`db/insert_org.sql`:* Safely clears child tables first and seeds initial departments, employees, RBAC accounts, organisations, and HR contacts.

#shot("screenshots/12_database_tables.png", "Database verification in H2 Console showing all 5 relational tables and joined organisation/HR rows.")
#shot("screenshots/12_database_tables_2.png", "Users table showing both Google OAuth accounts persisted with ADMIN and USER roles.")

// ============================================================================
= OAuth 2.0 Login Flow & RBAC

== End-to-End Authentication Architecture
1. *Frontend Config Discovery:* React queries `GET /api/auth/config` (`googleEnabled`, `googleClientId`, `devLoginEnabled`) and renders the Google Identity Services button (`VITE_GOOGLE_CLIENT_ID`).
2. *Google ID Token Acquisition:* When the user signs in with Google, Google's GIS popup returns a signed JWT (`idToken`) directly to the browser callback â€” no client secret or redirect URI round-trip is required.
3. *Server-Side JWK Verification (`GoogleJwkTokenVerifier`):*
   - Extracts `kid` from the JWT header and fetches Google's RSA public keys from `https://www.googleapis.com/oauth2/v3/certs` (cached for 15 minutes).
   - Verifies the RS256 signature via `jjwt`, then validates `iss` (`accounts.google.com` / `https://accounts.google.com`), `aud` (must equal `GOOGLE_CLIENT_ID`), `exp`, and `email_verified = true`.
4. *Role-Based Access Control (`AuthService.resolveRole`):*
   - Grants *`ADMIN`* if the email matches `ADMIN_EMAILS` (`davrid510@gmail.com`) *or* links to an `employees` row in `OUTREACH_DEPARTMENT_NAME` (`Outreach`).
   - Any other verified Google email (e.g., `dumbscheiss@gmail.com`) is auto-provisioned with *`USER`* (read-only).
5. *App JWT & Endpoint Guards (`SecurityConfig` + `JwtAuthenticationFilter`):*
   - `AuthService` returns an HS256 JWT (`accessToken`, TTL `3600s`) which React stores in `sessionStorage` and sends as `Authorization: Bearer <token>`.
   - `GET /api/organisations/*` allows any authenticated user (`ADMIN` or `USER`).
   - `POST`, `PUT`, and `DELETE` on `/api/organisations/*` require `hasRole("ADMIN")`.

#shot("screenshots/01_login_page.png", "Login portal displaying the centered Google OAuth Sign-In button.")
#shot("screenshots/02_google_account_chooser.png", "Google OAuth account chooser listing both test accounts (ADMIN and USER).")
#shot("screenshots/03_admin_dashboard.png", "Authenticated ADMIN view (davrid510@gmail.com) with Register, Edit, and Delete controls enabled.")
#shot("screenshots/10_user_role_403.png", "Authenticated USER view (dumbscheiss@gmail.com) showing View-Only mode and HTTP 403 Forbidden enforcement.")

// ============================================================================
= API Abstraction & Contracts

== Frontend API Abstraction (`frontend/src/api/client.js`)
UI components never call `fetch` directly. All requests route through `apiRequest(path, { method, body, token })`, which:
- Prepends `VITE_API_BASE_URL` (`/api`, proxied by Vite to `http://localhost:8080`).
- Automatically sets `Content-Type: application/json` and `Authorization: Bearer <token>`.
- Handles `204 No Content` responses cleanly and converts any `4xx` response body into a typed `ApiClientError(status, message, fieldErrors)`.

== REST API Contract Summary

#table(
  columns: (0.7fr, 1.5fr, 0.9fr, 2.2fr),
  inset: 6pt,
  stroke: 0.5pt + rgb("#cbd5e1"),
  fill: (_, y) => if y == 0 { rgb("#1e3a8a") } else if calc.odd(y) { rgb("#f8fafc") } else { white },
  table.header(
    text(fill: white, weight: "bold")[Method],
    text(fill: white, weight: "bold")[Endpoint],
    text(fill: white, weight: "bold")[Access],
    text(fill: white, weight: "bold")[Behaviour & Status Codes],
  ),
  [`GET`], [`/api/auth/config`], [Public], [`200 OK`: returns `{ googleEnabled, googleClientId, devLoginEnabled }`],
  [`POST`], [`/api/auth/google`], [Public], [`200 OK` with `{ accessToken, tokenType, expiresIn, user }`; `401` on invalid token],
  [`POST`], [`/api/auth/dev-login`], [Public\*], [`200 OK` if `APP_AUTH_DEV_LOGIN_ENABLED=true`; `403` when disabled],
  [`GET`], [`/api/users/me`], [Authenticated], [`200 OK`: current `UserResponse`; `401` if unauthenticated],
  [`GET`], [`/api/organisations?q=`], [Authenticated], [`200 OK`: lists all or filters by org name, address, or HR name/email],
  [`GET`], [`/api/organisations/{id}`], [Authenticated], [`200 OK`: single `OrganisationResponse`; `404` if missing],
  [`POST`], [`/api/organisations`], [`ROLE_ADMIN`], [`201 Created` + `Location` header; `400` validation/dup HR, `403` non-admin, `409` dup name],
  [`PUT`], [`/api/organisations/{id}`], [`ROLE_ADMIN`], [`200 OK`: updates org and replaces HR contacts; `400`/`403`/`404`/`409`],
  [`DELETE`], [`/api/organisations/{id}`], [`ROLE_ADMIN`], [`204 No Content` (cascades HR rows); `403` non-admin, `404` if missing],
)

#shot("screenshots/11_swagger_api.png", "OpenAPI / Swagger UI at /swagger-ui.html documenting Auth and Organisation endpoints.")

// ============================================================================
= Exception Handling & Validation

All expected errors return a uniform `ApiError` JSON envelope with *zero `500 Internal Server Error` leaks*:

```json
{
  "timestamp": "2026-12-08T13:09:37Z",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed: Contact number must be 7-25 valid phone characters",
  "path": "/api/organisations",
  "fieldErrors": {
    "hrContacts[0].contactNumber": "Contact number must be 7-25 valid phone characters"
  }
}
```

- *`400 Bad Request`:* Jakarta `@Valid` DTO failures (`MethodArgumentNotValidException` populating `fieldErrors`), malformed JSON (`HttpMessageNotReadableException`), or duplicate HR emails within the same request (`BadRequestException`).
- *`401 Unauthorized`:* Missing/expired/invalid JWT (`SecurityConfig` `AuthenticationEntryPoint`) or failed Google ID token verification (`UnauthorizedException`).
- *`403 Forbidden`:* Authenticated `USER` attempting `POST`, `PUT`, or `DELETE` (`SecurityConfig` `AccessDeniedHandler` / `ForbiddenException`).
- *`404 Not Found`:* Requesting, updating, or deleting a non-existent organisation ID (`OrganisationNotFoundException`).
- *`409 Conflict`:* Case-insensitive duplicate organisation name on create or update (`DuplicateOrganisationException`) or database integrity violation (`DataIntegrityViolationException`).

#shot("screenshots/09_validation_400.png", "Validation error handling (HTTP 400) displaying inline field errors in the UI and structured ApiError JSON in DevTools.")

// ============================================================================
= Working Application Walkthrough

== Creating & Viewing Organisations
Outreach admins can register a partner with one or more HR contacts in a single modal; the newly created record immediately appears at the top of the directory.
#shot("screenshots/04_register_modal.png", "Register Organisation modal with multiple HR contacts.")
#shot("screenshots/05_created_org.png", "Newly registered organisation rendered at the top of the directory.")

== Searching, Modifying & Deleting
The directory supports instant keyword search across organisation name, address, and HR fields, inline editing of HR contacts, and two-step cascading deletion.
#shot("screenshots/06_search_filter.png", "Keyword search filtering organisations by name, address, or HR details.")
#shot("screenshots/07_edit_org.png", "Editing an existing organisation's details and HR contacts.")
#shot("screenshots/07_edit_org_2.png", "Directory reflecting the saved modification.")
#shot("screenshots/08_delete_org.png", "Deleting an organisation with cascading cleanup of child HR contacts.")

#pagebreak()

// ============================================================================
= Verification & Extensibility

== Automated Test Results
- *Backend Integration Tests (`mvn test`):* *8 / 8 passed* (`AuthControllerIntegrationTest` and `OrganisationControllerIntegrationTest`), covering Google OAuth role mapping, JWT auth (`401`), RBAC enforcement (`403`), full CRUD + search, cascade delete (`404`), validation `fieldErrors` (`400`), and duplicate conflict (`409`).
- *Frontend Unit Tests (`bun test`):* *3 / 3 passed* (`client.test.js`), verifying Bearer token injection, `204` handling, and `ApiClientError` parsing.
- *Production Bundle (`vite build`):* Built cleanly (`37` modules transformed, zero errors).

== Where to Modify Code to Extend Features (Viva Reference)
- *Add a new field (e.g., `website`):* Add column in `db/create_org.sql`, field in `Organisation.java`, validation + mapping in `OrganisationRequest.java` / `OrganisationResponse.java` / `OrganisationService.java`, and input/display in `OrganisationFormModal.jsx` / `OrganisationsPage.jsx`.
- *Extend search criteria:* Update the JPQL `WHERE` clause in `OrganisationRepository.searchByKeyword`.
- *Change permissions or allowed admin departments:* Update `ADMIN_EMAILS` / `OUTREACH_DEPARTMENT_NAME` in `.env`, `AuthService.resolveRole`, or route matchers in `SecurityConfig.java`.
- *Add new validation or error codes:* Update DTO annotations (`@NotBlank`, `@Pattern`, `@Email`) or add an `@ExceptionHandler` in `ApiExceptionHandler.java`.

