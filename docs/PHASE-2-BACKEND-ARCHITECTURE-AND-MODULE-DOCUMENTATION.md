# SmartHRMS — Phase 2: Backend Architecture and Module Documentation

**Status:** Approved on 27 December 2026. Implementation continues without further approval gates, per user instruction.  
**Depends on:** Phase 1 frontend analysis (approved 27 December 2026).  
**Date:** 27 December 2026

This document describes how the Spring Boot backend will be structured, how each module will work, and how company isolation and security will be enforced. It does **not** create tables or Java classes. Detailed Oracle columns and the ER diagram belong to Phase 3.

---

## 1. Purpose of Phase 2

Phase 1 listed what the Angular screens actually do. Phase 2 answers:

1. How the backend is layered
2. How a request travels from Angular to Oracle
3. How companies stay isolated
4. How login, roles, and permissions work
5. What each backend module owns
6. Which Phase 1 questions are treated as working defaults until you change them

---

## 2. Local environment findings

These were checked on this machine. Nothing in Oracle was created, altered, or dropped.

| Item | Finding |
|---|---|
| Oracle listener | `localhost:1521` is reachable |
| Login | User `PDBADMIN` connected successfully |
| Container / service | `FREEPDB1` / `freepdb1` |
| Existing tables for `PDBADMIN` | **0** (empty schema) |
| SQL Developer | Installed |
| Java requested | Java 21 |
| Java installed | JDK 17 (`JAVA_HOME`) and JDK 26 (on PATH). **JDK 21 is not installed** |
| Maven | Not on PATH. IntelliJ has a bundled Maven. Phase 5 will use the Maven Wrapper |

**Credential handling:** the database password will **not** be written into source files or this document. Phase 4 will read:

- `ORACLE_HOST`
- `ORACLE_PORT`
- `ORACLE_SERVICE`
- `ORACLE_USERNAME`
- `ORACLE_PASSWORD`

from environment variables.

**Java 21:** please install JDK 21 before Phase 5, or tell me to target JDK 17. Spring Boot 3.x can run on 17, but your brief asked for 21.

---

## 3. Working defaults for unanswered Phase 1 questions

You approved Phase 1 and sent the database connection. The open questions were not answered, so Phase 2 uses these defaults. You can override any of them.

| # | Topic | Default used from Phase 2 onward |
|---|---|---|
| 1 | API URL | Backend listens on `http://localhost:8080`. APIs live under `/api`. Phase 15 will change Angular `environment.ts` from `https://localhost:5001/api` and explain why. |
| 2 | Chat realtime | Spring WebSocket with STOMP. Phase 15 will make a small Angular chat change because the current client expects SignalR. |
| 3 | Microsoft login | Leave unimplemented. The button can keep showing “not set up”. |
| 4 | Forgot password | Create a reset token. In development, log the token. SMTP can be added later. |
| 5 | Leave weekends | Match the current Leave screen: Saturday and Sunday are not counted. |
| 6 | Helpdesk | Keep `Open` and `Resolved` only. |
| 7 | Profile payslips | Backend will return payslip data so Phase 15 can fill the empty tab. |
| 8 | Payslip PDF | Keep jsPDF in Angular. Backend returns the payslip numbers. |
| 9 | Meetings | Persist schedule, participants, cancel, join, complete. Live camera room stays in the browser. |
| 10 | Files | Persist documents and chat attachments on the server. Meeting recordings stay local unless you ask otherwise. |
| 11 | Reports | Server can generate CSV. Schedules stored in Oracle. Email delivery later. |
| 12 | Tax vs payroll | Declarations stay independent of TDS, matching the current screens. |
| 13 | Leftover screens | Ignore unused `AdminDataService` username/industry model. Follow live `TenantService` screens. |
| 14 | Oracle | Connection verified. Details above. |
| 15 | Seed data | Development seed: Super Admin, `acme-india`, `globex`, and the current demo users, with BCrypt passwords. |
| 16 | Employee id | Store a real `employee_code` such as `E101`. |
| 17 | Header search / bell | Leave as UI-only. |
| 18 | Scope | All 31 live routes are in backend scope. |

---

## 4. Technology stack

| Layer | Choice |
|---|---|
| Language | Java 21 (once JDK 21 is installed) |
| Framework | Spring Boot 3.x |
| Web | Spring Web REST |
| Security | Spring Security + JWT access token + refresh token |
| Persistence | Spring Data JPA + Hibernate |
| Database | Oracle Free, service `FREEPDB1` |
| Validation | Jakarta Bean Validation |
| Mapping | DTOs only on the API; entities stay inside the service layer |
| Docs | springdoc OpenAPI / Swagger UI |
| Build | Maven Wrapper |
| Realtime | Spring WebSocket + STOMP |
| Files | Local folder in development; metadata in Oracle |
| Dev schema | Hibernate `ddl-auto=update` only after Phase 3 approval |
| Production schema | Flyway later |
| Tests | JUnit 5 + Spring Boot Test |
| API testing | Postman collection, added as modules land |

---

## 5. Layered architecture

Every module uses the same layers. Controllers stay thin.

```
Angular screen
    -> REST controller          HTTP, validation, status codes
        -> service              business rules copied from Angular services
            -> repository       Spring Data JPA queries
                -> Oracle
```

| Layer | Responsibility | Must not do |
|---|---|---|
| Controller | Accept JSON, validate input, return DTOs and HTTP status | Business rules, SQL, password hashing |
| Service | Rules, company checks, notifications, audit | HTTP details |
| Repository | Load and save rows for the current company | Authorization decisions |
| Entity | Table mapping | JSON responses |
| DTO | Request and response shape matching Angular models | Persistence |
| Security | JWT, roles, permissions, company context | Feature workflows |
| Exception handler | Turn errors into one JSON shape | Hide the real business message from the UI |

**Simple Java meaning**

- A **controller** is the receptionist: it receives the request and hands it on.
- A **service** is the rule book: “cannot check in twice”, “leave cannot start in the past”.
- A **repository** is the filing clerk: it reads and writes Oracle.
- An **entity** is the Java picture of one table.
- A **DTO** is the JSON packet sent to Angular. Passwords never go in a DTO.

---

## 6. Package structure

```
backend/                                 Maven project (created in Phase 5)
  pom.xml
  mvnw / mvnw.cmd
  src/main/java/com/smarthrms/
    SmartHrmsApplication.java
    config/                              CORS, OpenAPI, JPA, WebSocket, files
    security/                            JWT filter, token service, company context
    common/                              ApiResponse, exceptions, paging, audit helper
    auth/
    company/
    user/
    employee/
    organization/
    attendance/
    leave/
    shift/
    timesheet/
    approval/
    payroll/
    expense/
    declaration/
    document/
    chat/
    meeting/
    announcement/
    notification/
    helpdesk/
    performance/
    recruitment/
    asset/
    training/
    survey/
    dashboard/
    analytics/
    report/
    audit/
    settings/
  src/main/resources/
    application.properties               no passwords; uses ${ORACLE_PASSWORD} etc.
    db/migration/                        Flyway, production only, later
  src/test/java/com/smarthrms/
  uploads/                               local files, gitignored
```

Each feature package contains `controller`, `service`, `repository`, `entity`, `dto`.

---

## 7. Request lifecycle

Example: Employee clicks **Check in**.

1. Angular will later send `POST /api/attendance/check-in` with `Authorization: Bearer <accessToken>`.
2. CORS allows `http://localhost:4200`.
3. JWT filter checks signature and expiry.
4. Security loads the user, role, permissions, and `companyId`.
5. If the user is Super Admin and has switched company, the server uses that switched company only after confirming the Super Admin role.
6. Controller checks the caller is authenticated.
7. Attendance service repeats the current UI rules:
   - Super Admin cannot clock in
   - already checked in → error
   - already checked out → error
   - approved leave today → error
8. Repository saves one attendance row for that user, company, and date.
9. Audit log records the action.
10. Response DTO returns punch-in time. Password and token internals are not included.

If the JWT is missing or expired, the API returns **401**.  
If the user is logged in but lacks permission, the API returns **403**.  
If a business rule fails, the API returns **400** with the same kind of message the Angular screen already shows.

---

## 8. Multi-company isolation

SmartHRMS is one application used by many companies.

**Rules**

- Every business table except platform-level company records carries `company_id`.
- Super Admin has `company_id = null` and logs in with company code `platform`.
- Super Admin may switch the active company. The server stores that choice in the security context / token claims after verifying the Super Admin role.
- Company users can never switch tenant.
- A request that includes another company’s id is ignored or rejected. The server uses the authenticated company.
- Unique keys are company-scoped, for example `(company_id, email)` and `(company_id, user_id, work_date)`.

**Simple SQL meaning**

`company_id` is a stamp on each row. A query for Acme India must add `WHERE company_id = :currentCompany`. Without that stamp, Globex data could leak.

**Hibernate filter / service guard**

Phase 5+ will enforce isolation in two places:

1. Service methods always take company id from security context
2. Repository queries always include `companyId`

Relying on Angular to send the correct company id is not allowed.

---

## 9. Authentication and authorization architecture

### 9.1 Login

Live screen fields: company code, email, password.

1. Find active company by code, or treat `platform` as Super Admin.
2. Find active user by company + email.
3. Compare password with BCrypt hash.
4. Issue access token (short life) and refresh token (stored, revocable).
5. Return user profile, role name, initials, permissions. Never return the password hash.

### 9.2 Tokens

| Token | Purpose | Storage |
|---|---|---|
| Access token | Sent on every API call | Angular memory / local session, later replacing `mock-jwt-token` |
| Refresh token | Get a new access token | Oracle `refresh_tokens`, hashed |

Logout deletes or revokes the refresh token. Access tokens expire on their own.

### 9.3 Password flows required by the UI

| Flow | Screen |
|---|---|
| Login | `/auth` |
| Logout | Header |
| Change password | Profile → Security |
| Forgot password | Login modal |
| Reset password | Needed by forgot-password; UI currently has no reset page, so the API will exist and Phase 15 can add a minimal reset screen only if you approve that frontend change |

### 9.4 Roles and permissions

Live roles: Super Admin, Company Admin, HR Manager, Manager, Employee, plus custom company roles.

Permission keys stay identical to the frontend:

- Menu keys = route names (`employees`, `payroll`, `chat`, …)
- Action keys: `leave.approve`, `employees.all`, `employees.manage`, `payroll.manage`, `payroll.approve`, `announcements.publish`
- Always on: `dashboard`, `profile`, `notifications`

**covers() rule:** a user cannot grant a role that contains a permission they do not hold.

**Scope rule:** Manager sees direct reports. HR/Admin with `employees.all` see the company. Nobody approves their own request.

### 9.5 Account state

- Disabled user cannot log in
- Disabled company blocks its users
- Super Admin can enable/disable companies
- Exit completion disables the login

---

## 10. Common API conventions

Base path: `/api`

**Success**

```json
{
  "success": true,
  "message": "Checked in.",
  "data": { "date": "2026-12-27", "in": "09:04" }
}
```

**Error**

```json
{
  "success": false,
  "message": "You have already checked in today.",
  "errors": {}
}
```

| HTTP status | When |
|---|---|
| 200 | Read or successful update |
| 201 | Created |
| 400 | Validation or business rule |
| 401 | Not logged in / token expired |
| 403 | Logged in but not allowed |
| 404 | Row not found **in this company** |
| 409 | Duplicate email, company code, asset tag, and similar |

List APIs accept `q`, `page`, `size`, `sort`, plus the filters already on screen. Angular currently filters in the browser, so Phase 15 can keep calling unpaged lists at first if needed. The backend will still support paging.

Dates: `YYYY-MM-DD`. Times: `HH:mm`. Months: `YYYY-MM`.

---

## 11. Cross-cutting services

These are shared, not copied into every module.

| Service | Job |
|---|---|
| `AuthService` | Login, refresh, logout, current user |
| `CompanyContext` | Current company id from the token |
| `PermissionChecker` | `can(permission)` and `covers(permissions)` |
| `NotificationPublisher` | Create inbox rows used by Approvals, Leave, Payroll, and others |
| `AuditLogger` | Write company audit rows |
| `FileStorageService` | Save/read files on disk after type and size checks |
| `SettingsReader` | Company work hours, grace, weekly off, PF/ESI/PT, leave quotas |

---

## 12. Module documentation

Each module lists Angular owner, backend owner, main rules, and dependencies. API lists stay in the Phase 1 document.

### 12.1 Auth

- **Angular:** `LoginComponent`, `AuthService`, `auth.interceptor`, guards
- **Backend:** `auth` package
- **Rules:** company code + email + password; min 8 characters; disabled user/company blocked
- **Depends on:** companies, users, roles

### 12.2 Company

- **Angular:** `CompaniesComponent`, Super Admin switcher
- **Backend:** `company` package
- **Rules:** unique lowercase code; cannot use `platform`; create first Company Admin in the same transaction; enable/disable
- **Depends on:** users, settings (copy defaults)

### 12.3 User and role

- **Angular:** `UsersComponent`, `RolesComponent`
- **Backend:** `user` package
- **Rules:** unique email per company; cannot assign Super Admin from a company screen; cannot edit yourself; reporting line cannot loop; custom role names unique per company; cannot delete a role that still has users
- **Depends on:** companies, permissions catalog

### 12.4 Settings

- **Angular:** `SettingsComponent`
- **Backend:** `settings` package
- **Rules:** end time after start; grace 0–120; at most 3 weekly offs; quotas 0–60; PF/ESI > 0; PT ≥ 0
- **Used by:** attendance, leave, timesheets, payroll

### 12.5 Employee

- **Angular:** `EmployeesComponent`
- **Backend:** `employee` package
- **Rules:** Manager sees team; HR sees company; CSV import up to 500 rows; onboarding checklist; offboarding blocked until tasks, last day, and asset return are done
- **Depends on:** users, departments, designations, assets, leave queue

### 12.6 Organization

- **Angular:** `OrganizationComponent`
- **Backend:** `organization` package
- **Rules:** unique department/designation names per company; cannot delete if people are assigned; department head must be a company user
- **Depends on:** employees

### 12.7 Profile

- **Angular:** `ProfileComponent`
- **Backend:** `user` / `employee` profile endpoints
- **Rules:** self-edit only phone, location, bio; change password requires current password
- **Depends on:** attendance, leave, payroll payslips

### 12.8 Attendance

- **Angular:** `AttendanceComponent`, `AttendanceService`, dashboard check-in
- **Backend:** `attendance` package
- **Rules:** one row per user per day; late after shift start + grace; weekly off unless rostered; regularization categories and one open request per day
- **Depends on:** settings, shifts, leave, notifications

### 12.9 Leave

- **Angular:** `LeaveComponent`, dashboard approve/reject
- **Backend:** `leave` package
- **Rules:** no past start; no overlap; half day only on one date; pending and approved days reduce balance; Super Admin cannot apply
- **Depends on:** settings/leave types, notifications

### 12.10 Shift

- **Angular:** `ShiftsComponent`
- **Backend:** `shift` package
- **Rules:** unique shift names; cannot delete a shift used on the roster; cannot edit past days or leave days; night shift hours wrap midnight
- **Depends on:** employees, leave, notifications

### 12.11 Timesheet

- **Angular:** `TimesheetsComponent`
- **Backend:** `timesheet` package
- **Rules:** week starts Monday; hours 0–24; no future days; one row per project; submit locks the week; reject needs a reason
- **Depends on:** projects, settings, attendance, leave, notifications

### 12.12 Approval

- **Angular:** `ApprovalsComponent`
- **Backend:** `approval` package
- **Rules:** combined inbox of leave, regularization, expense, timesheet; same decide rules as each module
- **Depends on:** those four modules

### 12.13 Payroll

- **Angular:** `PayrollComponent`, `PayrollService`
- **Backend:** `payroll` package
- **Rules:** basic > 0; future month blocked; draft can be recalculated; approved/paid locked; preparer cannot approve own run; LOP from Absent days; approved expenses reimbursed on pay; PF/ESI/PT from company settings
- **Depends on:** salary structures, attendance, expenses, settings, notifications

### 12.14 Expense

- **Angular:** `ExpensesComponent`
- **Backend:** `expense` package
- **Rules:** amount 1 to 500000; not future; within 90 days; description ≥ 5; withdraw only while Pending
- **Depends on:** notifications, payroll

### 12.15 Tax declaration

- **Angular:** `DeclarationsComponent`
- **Backend:** `declaration` package
- **Rules:** one declaration per user per FY; Old-regime caps; return needs a note
- **Depends on:** notifications, audit

### 12.16 Document

- **Angular:** `DocumentsComponent`
- **Backend:** `document` package
- **Rules:** 25 MB max; empty file rejected; Super Admin cannot upload; only HR/Admin add company policies; owner or HR can delete according to current screen rules
- **Depends on:** file storage

### 12.17 Chat

- **Angular:** `ChatComponent`, `SignalRService`
- **Backend:** `chat` package + WebSocket
- **Rules:** same-company members only; 10 MB attachments; unread counts; All Company group
- **Depends on:** users, file storage
- **Phase 15 note:** Angular currently expects SignalR. Default is STOMP, which needs a small frontend service change.

### 12.18 Meeting

- **Angular:** `MeetingsComponent`, `MeetingService`
- **Backend:** `meeting` package
- **Rules:** title/date/times required; end after start; no past date; overlapping slot rejected
- **Depends on:** users
- Live video stays a browser feature under the default.

### 12.19 Announcement

- **Angular:** `AnnouncementsComponent`
- **Backend:** `announcement` package
- **Rules:** publish permission required; text 5–500; like toggle; pin by publisher

### 12.20 Notification

- **Angular:** `NotificationsComponent`, layout badges
- **Backend:** `notification` package
- **Rules:** users see only their rows; mark one/all read; clear all; open navigates to stored link

### 12.21 Helpdesk

- **Angular:** `HelpdeskComponent`
- **Backend:** `helpdesk` package
- **Rules:** Super Admin cannot raise; title 5–180; agents see all tickets; SLA High 8h / Normal 24h / Low 72h

### 12.22 Performance

- **Angular:** `PerformanceComponent`
- **Backend:** `performance` package
- **Rules:** employees manage own goals; managers review only people in scope; comment required

### 12.23 Recruitment

- **Angular:** `RecruitmentComponent`
- **Backend:** `recruitment` package
- **Rules:** interview date before Interview stage; CTC before Hired; openings cannot drop below hired count; convert creates employee login

### 12.24 Asset

- **Angular:** `AssetsComponent`
- **Backend:** `asset` package
- **Rules:** unique tag per company; assign only Available assets to active employees; cannot retire while Assigned

### 12.25 Training

- **Angular:** `TrainingComponent`
- **Backend:** `training` package
- **Rules:** title ≥ 3; due date not in the past; optional department audience; employee marks own completion

### 12.26 Survey

- **Angular:** `SurveysComponent`
- **Backend:** `survey` package
- **Rules:** one response per user; rating questions required; anonymous results hide user id

### 12.27 Dashboard, analytics, reports, audit

- **Dashboard / analytics:** read-only aggregates from the modules above
- **Reports:** eight CSV reports with the same permission gates as the Reports screen
- **Audit:** company log, search, CSV export; written by other modules

---

## 13. File storage architecture

| Kind | Limit from UI | Storage |
|---|---|---|
| Documents | 25 MB | Disk + `documents` metadata |
| Chat attachments | 10 MB | Disk + `chat_attachments` metadata |
| Profile images | Not on current screens | Not required yet |
| Meeting recordings | Browser memory today | Not persisted under the default |

Download endpoints check company and permission before streaming the file. Files are not stored as Oracle BLOBs.

Development folder: `backend/uploads/{companyId}/...`

---

## 14. Security architecture

- BCrypt for passwords
- JWT validation on every `/api/**` route except login, refresh, forgot/reset password, and Swagger
- Permission checks on controllers or service methods
- Company check on every business query
- Bean Validation on request DTOs
- JPA parameterized queries only
- No password, hash, or refresh token in logs or responses
- Audit log for admin and money actions already recorded by the UI
- CORS limited to the Angular origin
- File type and size checks before save

---

## 15. Angular integration plan (Phase 15, not now)

The frontend will keep its layout and screens. Only the data services change from `localStorage` to HTTP.

Expected small frontend changes, each explained before it is made:

1. `environment.ts` API URL
2. Login/session handling for real JWT + refresh
3. Chat realtime client if STOMP is used
4. Optional reset-password page if you want forgot-password to work end to end

No visual redesign.

---

## 16. Testing approach

Each module is not marked complete until:

1. API tested against Oracle
2. Company isolation tested (Acme user cannot read Globex rows)
3. Permission tested (Employee cannot prepare payroll)
4. Business rule tested (duplicate check-in, overlapping leave, and so on)

Phase 16 adds the Postman collection covering auth, employees, isolation, departments, attendance, leave, payroll, and chat.

---

## 17. Implementation order after this phase

Unchanged from your sequence:

3. Oracle schema and ER diagram — **approval required before entities**  
4. Oracle connectivity and Hibernate  
5. Spring Boot project structure  
6. Auth  
7. Company  
8. Employee  
9. Department and designation  
10. Attendance  
11. Leave  
12. Payroll  
13. Chat and files  
14. Notifications and reports  
15. Angular integration  
16. Testing and docs  

Timesheets, shifts, expenses, and the other live modules will be placed with the nearest phase so no frontend screen is skipped.

---

## 18. What I need from you

Please reply with:

1. **Approved** for Phase 2, or the architecture changes you want
2. Any default in section 3 you want changed
3. Whether you will install **JDK 21**, or whether I should target the installed **JDK 17**

I will not start Phase 3 (schema and ER diagram) until you approve Phase 2. I will not write Java code in Phase 3 either; Phase 3 is database design only.
