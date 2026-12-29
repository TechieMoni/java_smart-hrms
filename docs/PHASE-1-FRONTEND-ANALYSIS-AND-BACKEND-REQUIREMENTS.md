# SmartHRMS — Phase 1: Frontend Analysis and Backend Requirements

**Status:** Approved on 27 December 2026. No Java backend code has been written.  
**Source of truth:** Angular 17 app in `SmartHRMS/src`.  
**Date:** 26 December 2026

This document describes what the existing frontend actually does, then lists the backend APIs, Oracle tables, relationships, and architecture needed to support it. Features that exist only in your original brief (for example HR Admin, WFH approvals, or a generic HRMS template) are **not** treated as required unless the Angular code implements them.

---

## 1. How the frontend works today

The Angular app is a complete HRMS **user interface**, but it does **not** talk to a real server yet.

| Finding | What it means for the backend |
|---|---|
| No `HttpClient` calls exist in feature code | Every screen currently reads and writes browser storage |
| `AuthService.login()` checks `TenantService` in `localStorage` | Login, users, companies, and roles must move to Oracle |
| Feature data is stored per company via `CompanyStore` (`smart_hrms_{companyId}_…`) | Company isolation already exists in the UI and must be enforced on the server |
| Documents are stored in IndexedDB (`smart_hrms_files`) | Files must move to server storage; metadata goes to Oracle |
| `environment.ts` points at `https://localhost:5001/api` and SignalR hub `/hubs/chat` | Those URLs look like a planned .NET API. The Java backend should either match them or the frontend environment files will need a small, explained change in Phase 15 |
| SignalR is **disabled** in development (`features.signalR: false`) | Chat currently lives only in component memory |
| JWT is a mock string: `'mock-jwt-token'` | Real JWT access + refresh tokens are required |
| Passwords are stored in plain text in `TenantService` | Backend must hash with BCrypt and never return passwords |
| Lists are filtered in the browser; there is **no pagination** | APIs can still support page/size/sort, but Phase 15 must keep current screens working |

**Active data layer (used by routed screens):**  
`AuthService`, `TenantService`, `CompanyStore`, `AttendanceService`, `LeaveService`, `PayrollService`, `OrgService`, `SettingsService`, `NotificationService`, `AuditService`, `ExpenseService`, `HelpdeskService`, `AssetService`, `TimesheetService`, `MeetingService`, `MetricsService`.

**Unused leftover code (not routed):**  
`AdminDataService`, `PermissionService`, `OrganizationService`, `HrmsService`, plus `admin/companies/`, `admin/users/`, `admin/roles/`. These contain an older company/user model (username login, industry field, hashed passwords). The live screens use `TenantService` instead. Backend design follows the **live** screens.

---

## 2. Existing frontend modules

Angular 17, lazy-loaded feature modules/components, Tailwind CSS.

### 2.1 Route map

| Route | Module / component | Permission key |
|---|---|---|
| `/auth` | Login | Public |
| `/dashboard` | Dashboard | Always allowed |
| `/chat` | Chat | `chat` |
| `/meetings` | Meetings | `meetings` |
| `/announcements` | Announcements | `announcements` |
| `/notifications` | Notifications | Always allowed |
| `/attendance` | Attendance | `attendance` |
| `/timesheets` | Timesheets | `timesheets` |
| `/leave` | Leave | `leave` |
| `/performance` | Performance | `performance` |
| `/documents` | Documents | `documents` |
| `/training` | Training | `training` |
| `/surveys` | Surveys | `surveys` |
| `/helpdesk` | Helpdesk | `helpdesk` |
| `/payroll` | Payroll | `payroll` |
| `/expenses` | Expenses | `expenses` |
| `/declarations` | Tax declarations | `declarations` |
| `/employees` | Employees | `employees` |
| `/organization` | Organization | `organization` |
| `/shifts` | Shifts | `shifts` |
| `/approvals` | Approvals | `approvals` |
| `/recruitment` | Recruitment | `recruitment` |
| `/assets` | Assets | `assets` |
| `/analytics` | Analytics | `analytics` |
| `/reports` | Reports | `reports` |
| `/companies` | Companies | `companies` |
| `/users` | Users and logins | `users` |
| `/roles` | Roles and access | `roles` |
| `/settings` | Settings | `settings` |
| `/audit` | Audit log | `audit` |
| `/profile` | My profile | Always allowed |

Guards: unauthenticated users go to `/auth`. Logged-in users without a menu permission are sent back to `/dashboard`.

### 2.2 Roles that actually exist

From `rbac.ts` (this is what the live app uses):

| Role id | Display name | Scope |
|---|---|---|
| `super` | Super Admin | Platform. `companyId` is null. Logs in with company code `platform`. Can switch company. |
| `admin` | Company Admin | One company. All permissions except `companies`. |
| `hr` | HR Manager | One company. People, payroll prepare, recruitment, reports, users. |
| `manager` | Manager | Direct reports + own work. Can approve leave. |
| `employee` | Employee | Own work only. |

There is **no HR Admin** role in the live frontend. Custom company roles can be created on `/roles`. Built-in roles can be duplicated into a custom role; Super Admin cannot be edited.

Action permissions (not menu items):

- `leave.approve` — approve leave, regularizations, expenses, timesheets
- `employees.all` — see all employees and company-wide leave/claims/timesheets
- `employees.manage` — edit employee details, org, assets, training, surveys, helpdesk agent
- `payroll.manage` — salary structures and payroll prepare
- `payroll.approve` — approve and mark payroll paid
- `announcements.publish` — post and pin announcements

Always granted: `dashboard`, `profile`, `notifications`.

**Rule already in the UI:** a user cannot grant or manage more access than they themselves hold (`covers()`).

### 2.3 Demo accounts currently seeded in the browser

| Role | Company code | Email | Password |
|---|---|---|---|
| Super Admin | `platform` | `super@smarthrms.com` | `Super@123` |
| Company Admin | `acme-india` | `admin@acme.com` | `Admin@123` |
| HR Manager | `acme-india` | `hr@acme.com` | `Hr@12345` |
| Manager | `acme-india` | `manager@acme.com` | `Manager@123` |
| Employee | `acme-india` | `employee@acme.com` | `Employee@123` |

A second company `globex` is also seeded. These passwords must **never** be stored in plain text in Oracle.

---

## 3. Module-by-module analysis

Each section lists: component, functionality, required APIs, request fields, expected response, and Oracle tables.

Common response envelope recommended for every API:

```json
{
  "success": true,
  "message": "OK",
  "data": {},
  "timestamp": "2026-12-26T18:00:00Z"
}
```

Errors:

```json
{
  "success": false,
  "message": "Leave cannot start in the past.",
  "errors": { "from": "Leave cannot start in the past." },
  "timestamp": "2026-12-26T18:00:00Z"
}
```

The frontend currently throws `Error` with a human message. Phase 15 can map `message` onto the existing toast/error UI.

---

### 3.1 Authentication — `LoginComponent`

**Functionality**

- Login with company code + work email + password
- Remember company code and email in `localStorage` (never the password)
- Forgot-password modal (UI only today; it does not send email)
- Microsoft sign-in button (always fails: “Microsoft sign-in is not set up yet.”)
- Session stored as `{ userId, companyId, token }`
- Logout clears the session
- Super Admin can switch company from the header

**Validation**

- Company code: required, `^[a-zA-Z0-9-]+$`
- Email: required, valid email
- Password: required, minimum 8 characters
- Disabled user or disabled company cannot sign in
- Super Admin uses company code `platform`

**APIs**

| Method | Path | Request | Response |
|---|---|---|---|
| POST | `/api/auth/login` | `{ companyCode, email, password }` | `{ accessToken, refreshToken, expiresIn, user: { id, name, email, companyCode, role, initials, companyId, permissions[] } }` |
| POST | `/api/auth/refresh` | `{ refreshToken }` | New access token |
| POST | `/api/auth/logout` | Bearer token | Invalidate refresh token |
| POST | `/api/auth/forgot-password` | `{ email, companyCode? }` | Always a generic success message |
| POST | `/api/auth/reset-password` | `{ token, newPassword }` | Success |
| GET | `/api/auth/me` | Bearer | Current user + permissions + company |
| POST | `/api/auth/switch-company` | `{ companyId }` | Super Admin only; new token or updated session company |

**Tables:** `companies`, `users`, `roles`, `role_permissions`, `refresh_tokens`, `password_reset_tokens`

**Not implemented unless you ask:** Microsoft / Azure AD login.

---

### 3.2 Layout — `LayoutComponent`

**Functionality**

- Sidebar from `MENU`, filtered by permission
- Badges: pending approvals, unread notifications, open helpdesk tickets
- Super Admin company switcher
- Logout
- Header search box exists but does **nothing**
- Notification bell is decorative (does not open `/notifications`)
- PWA install prompt

**APIs**

| Method | Path | Purpose |
|---|---|---|
| GET | `/api/metrics/badges` | `{ approvalsPending, unreadNotifications, openTickets }` |
| GET | `/api/companies` | Super Admin switcher list |

Header search can stay UI-only unless you want a global search API later.

---

### 3.3 Dashboard — `DashboardComponent`

**Functionality**

- Check in / check out
- Stats: headcount, present today, on leave today, current month payroll status
- Weekly attendance percentage (Mon–Sat)
- Pending leave requests with Approve / Reject
- Today’s meetings
- Latest 3 of the current user’s notifications

**APIs**

| Method | Path | Response highlights |
|---|---|---|
| GET | `/api/dashboard` | `{ headcount, presentToday, presentPercent, onLeaveToday, pendingLeave, payrollStatus, payrollMonth, weekAttendance[{day, percent}], pendingLeaveRequests[], todaysMeetings[], recentNotifications[] }` |
| POST | `/api/attendance/check-in` | Today’s record |
| POST | `/api/attendance/check-out` | Today’s record |
| POST | `/api/leave/{id}/approve` | Updated leave |
| POST | `/api/leave/{id}/reject` | Updated leave |

**Tables:** `users`, `attendance_records`, `leave_requests`, `payroll_runs`, `meetings`, `notifications`

---

### 3.4 Companies — `CompaniesComponent`

**Functionality**

- List companies with user counts
- Add company: name, code, first admin name/email/password
- Enable / disable company
- No edit of industry, no delete on the live screen

**Validation**

- Name required
- Code: letters, numbers, hyphens; stored lowercase; unique; cannot be `platform`
- Admin password at least 8 characters
- Creating a company also creates its Company Admin user

**APIs**

| Method | Path | Request | Response |
|---|---|---|---|
| GET | `/api/companies` | — | `[{ id, code, name, active, userCount }]` |
| POST | `/api/companies` | `{ name, code, admin: { name, email, password } }` | Company |
| PATCH | `/api/companies/{id}/status` | `{ active: boolean }` | Company |

**Tables:** `companies`, `users`, `company_settings` (defaults copied on create)

---

### 3.5 Users and logins — `UsersComponent`

**Functionality**

- List company users, search name/email, filter by role
- Create login: name, email, password, role
- Change role, set manager, enable/disable
- Cannot edit yourself; cannot assign Super Admin; cannot grant a role whose permissions you do not fully hold
- Reporting line cannot loop

**APIs**

| Method | Path | Request |
|---|---|---|
| GET | `/api/users?q=&roleId=` | — |
| POST | `/api/users` | `{ name, email, password, roleId }` |
| PATCH | `/api/users/{id}` | `{ roleId?, managerId?, active? }` |

**Response user (never include password):**  
`{ id, companyId, name, email, roleId, roleName, managerId, active, status, title, dept, phone, joinDate }`

**Tables:** `users`, `roles`

---

### 3.6 Roles — `RolesComponent`

**Functionality**

- List built-in + custom roles
- Create / edit custom role name and permission checkboxes
- Duplicate a built-in role into a custom role
- Delete custom role only if no users are assigned
- Super Admin role is hidden
- `companies` permission cannot be granted to company roles
- Always-on permissions cannot be unchecked

**APIs**

| Method | Path | Request |
|---|---|---|
| GET | `/api/roles` | — |
| GET | `/api/permissions` | Catalog of menu + action keys |
| POST | `/api/roles` | `{ name, permissions[] }` |
| PUT | `/api/roles/{id}` | `{ name, permissions[] }` |
| DELETE | `/api/roles/{id}` | — |

**Tables:** `roles`, `role_permissions`, `permissions`

---

### 3.7 Settings — `SettingsComponent`

Company policy used by Attendance, Leave, Timesheets, and Payroll.

**Fields**

- `workStart`, `workEnd` (end must be after start)
- `graceMinutes` 0–120
- `weeklyOff` day numbers, at most 3
- Leave quotas: Casual, Sick, Earned, Comp-off — whole days 0–60
- `pfCeiling` > 0 (default 15000)
- `esiLimit` > 0 (default 21000)
- `ptMonthly` ≥ 0 (default 200)

**APIs:** `GET /api/settings`, `PUT /api/settings`  
**Tables:** `company_settings`, `leave_types` (quotas)

---

### 3.8 Employees — `EmployeesComponent`

**Functionality**

- HR/Admin see everyone; Manager sees direct reports only
- Search name/email/title; filter by status and department
- Status cards: Onboarding, Probation, Active, Disabled
- Add employee: name, email, password, role, title, department, join date, manager
- CSV import (max 500 rows). Columns: `name,email,password,role,title,dept,joinDate,managerEmail`
- Profile edit: name, title, dept, phone, joinDate, managerId
- Onboarding checklist (5 items) and advance Onboarding → Probation → Active
- Offboarding: reason, last working day, 5-item checklist, complete exit (disables login)
- Enable / disable account
- New department or title typed here is auto-added to master lists

**Validation**

- Name required
- Email format; unique **within the company**
- Password ≥ 8
- Phone (employee edit): `^\+?[0-9 -]{7,15}$`
- Join date `YYYY-MM-DD` on import
- Last working day cannot be in the past
- Exit cannot complete until every checklist item is done, last day has arrived, and no assets remain assigned

**APIs**

| Method | Path |
|---|---|
| GET | `/api/employees?q=&status=&dept=` |
| GET | `/api/employees/{id}` |
| POST | `/api/employees` |
| PUT | `/api/employees/{id}` |
| POST | `/api/employees/import` (CSV or JSON rows) |
| PATCH | `/api/employees/{id}/status` |
| PATCH | `/api/employees/{id}/active` |
| PUT | `/api/employees/{id}/onboarding-tasks` |
| POST | `/api/employees/{id}/offboarding` |
| PUT | `/api/employees/{id}/offboarding-tasks` |
| POST | `/api/employees/{id}/offboarding/cancel` |
| POST | `/api/employees/{id}/offboarding/complete` |

**Tables:** `users`, `employee_onboarding_tasks`, `employee_offboarding`, `employee_offboarding_tasks`, `departments`, `designations`

Employee documents are **not** on this screen; they live under Documents.

---

### 3.9 Organization — `OrganizationComponent`

**Functionality**

- Org chart from `managerId`
- Department list with head assignment, member counts
- Designation list
- Add / delete department and designation
- Cannot delete if people are still assigned
- Live screen does **not** rename departments (rename exists only in unused `OrganizationService`)

**APIs**

| Method | Path |
|---|---|
| GET | `/api/organization/chart` |
| GET/POST | `/api/departments` |
| PATCH | `/api/departments/{id}/head` `{ headUserId }` |
| DELETE | `/api/departments/{id}` |
| GET/POST | `/api/designations` |
| DELETE | `/api/designations/{id}` |

**Tables:** `departments`, `designations`, `users`

---

### 3.10 Profile — `ProfileComponent`

**Functionality**

- View name, role/title, department, generated employee id, manager, join date, email, phone, location, bio
- Edit only phone, location, bio
- Change password: current, new, confirm; new ≥ 8; new ≠ current
- Activity feed from last 30 days of attendance, leave, regularizations
- Payslips tab exists but the array is **never loaded** (always empty)

**Validation:** self-edit phone `^\+?[0-9 ()-]{8,20}$`

**APIs**

| Method | Path |
|---|---|
| GET | `/api/profile` |
| PUT | `/api/profile` `{ phone, location, bio }` |
| POST | `/api/profile/change-password` `{ currentPassword, newPassword }` |
| GET | `/api/profile/activity` |
| GET | `/api/payroll/my-payslips` (to fill the empty Payslips tab) |

**Tables:** `users`, `attendance_records`, `leave_requests`, `attendance_regularizations`, `payroll_lines`

---

### 3.11 Attendance — `AttendanceComponent` + `AttendanceService`

**Functionality**

- One record per person per day: punch in, punch out
- Monthly calendar with statuses: Present, Late, Leave, Absent, Weekend, Scheduled
- Summary: present days, late arrivals, leave days, average workday
- Managers/HR can view team attendance
- Regularization for Late or Absent days
- CSV export of the month

**Business rules the API must repeat**

- Super Admin cannot clock in
- Cannot check in twice; cannot check out without check in; cannot check out twice
- Cannot check in on approved leave
- Late if punch-in > shift start (or company `workStart`) + grace minutes
- Days before first attendance / join date are blank, not Absent
- Weekly off days are Weekend unless the person is rostered
- Regularization: category required; punch-out after punch-in; reason required; no future dates; only one non-rejected request per day
- Categories: Late arrival, Missing punch, Early departure, Absent day
- Approver is the manager, otherwise Company Admin / HR Manager
- Approved regularization writes punch in/out onto the attendance record

**APIs**

| Method | Path |
|---|---|
| POST | `/api/attendance/check-in` |
| POST | `/api/attendance/check-out` |
| GET | `/api/attendance/today` |
| GET | `/api/attendance/month?userId=&year=&month=` |
| GET | `/api/attendance/export?userId=&year=&month=` |
| POST | `/api/attendance/regularizations` |
| GET | `/api/attendance/regularizations/mine` |
| GET | `/api/attendance/regularizations/queue` |
| POST | `/api/attendance/regularizations/{id}/approve` |
| POST | `/api/attendance/regularizations/{id}/reject` |

**Tables:** `attendance_records`, `attendance_regularizations`, `shift_roster`, `shifts`, `company_settings`, `leave_requests`

---

### 3.12 Leave — `LeaveComponent` + `LeaveService`

**Functionality**

- Balances for Casual 12, Sick 10, Earned 18, Comp-off 2 (overridable in Settings)
- Apply: type, from, to, reason, optional half day (First half / Second half)
- History filter: All / Pending / Approved / Rejected
- Cancel pending request (balance restored)
- Approval happens on Dashboard and Approvals, not on the Leave page itself

**Rules**

- Super Admin cannot apply
- Cannot start in the past
- End date ≥ start date
- Cannot span two calendar years
- No overlapping Pending/Approved leave
- Weekend days (Sat/Sun in current code) are not counted — **note:** Settings weekly-off can differ from Sat/Sun; this is an inconsistency to confirm
- Half day only on a single date; counts as 0.5
- Pending + Approved days reduce balance
- Notify manager, or Admin/HR if no manager

**APIs**

| Method | Path |
|---|---|
| GET | `/api/leave/balances` |
| GET | `/api/leave/types` |
| POST | `/api/leave` `{ type, from, to, reason, halfDay? }` |
| GET | `/api/leave/mine?status=` |
| POST | `/api/leave/{id}/cancel` |
| GET | `/api/leave/queue` |
| POST | `/api/leave/{id}/approve` |
| POST | `/api/leave/{id}/reject` |
| GET | `/api/leave/calendar?from=&to=` |

**Tables:** `leave_types`, `leave_requests`, `company_settings`

---

### 3.13 Shifts — `ShiftsComponent`

**Functionality**

- Default shifts: Morning 09:00–18:00, Evening 14:00–23:00, Night 22:00–07:00
- HR/Admin define, edit, delete shifts (cannot delete if used on roster)
- Weekly roster for self + team
- Assign shift or Off; fill weekdays; copy last week
- Cannot edit past days or days on approved leave
- Night shift hours wrap past midnight
- Employee is notified when their shift changes

**APIs**

| Method | Path |
|---|---|
| GET/POST | `/api/shifts` |
| PUT/DELETE | `/api/shifts/{id}` |
| GET | `/api/shifts/roster?weekStart=` |
| PUT | `/api/shifts/roster` `{ userId, date, shiftId or null }` |
| POST | `/api/shifts/roster/fill` |
| POST | `/api/shifts/roster/copy-last-week` |

**Tables:** `shifts`, `shift_roster`

---

### 3.14 Timesheets — `TimesheetsComponent`

**Functionality**

- Weekly sheet starting Monday
- Rows: project, 7 day hours, note
- Save draft / submit
- Locked when Submitted or Approved
- Projects tab for HR: code, name, billable, active toggle
- Target hours from company work start/end, weekly offs, and leave
- Shows attendance hours beside each day

**Rules**

- Super Admin cannot log time
- Hours 0–24 per cell; day total ≤ 24
- No future days
- Each project once per week
- Submit requires some hours
- Reject requires a reason

**APIs**

| Method | Path |
|---|---|
| GET/POST | `/api/projects` |
| PATCH | `/api/projects/{id}/active` |
| GET | `/api/timesheets?week=` |
| PUT | `/api/timesheets` save draft |
| POST | `/api/timesheets/submit` |
| GET | `/api/timesheets/queue` |
| POST | `/api/timesheets/{userId}/{week}/approve` |
| POST | `/api/timesheets/{userId}/{week}/reject` `{ reason }` |

**Tables:** `projects`, `timesheets`, `timesheet_lines`

---

### 3.15 Approvals — `ApprovalsComponent`

Unified inbox for Leave, Regularization, Expense, Timesheet.  
Filters and pending counts. Approve / Reject. Timesheet reject asks for a reason.

**API:** `GET /api/approvals?kind=` returning a combined list, plus the decide endpoints above.

**Tables:** `leave_requests`, `attendance_regularizations`, `expense_claims`, `timesheets`

There is **no WFH** approval in the live app. WFH exists only in unused `HrmsService`.

---

### 3.16 Payroll — `PayrollComponent` + `PayrollService`

**Functionality**

- Employee: my paid payslips, YTD (Indian FY April–March), PDF download (currently generated in the browser with jsPDF)
- Manager (`payroll.manage`): salaries tab, payroll run, history, CSV export
- Salary structure per employee: basic, HRA, other, TDS
- Monthly adjustments: bonus, deduction, note
- Prepare draft → Approve (must be a **different** person from preparer) → Mark paid
- LOP from Absent days in the month
- Approved expenses are added as reimbursement and marked Reimbursed when payroll is paid
- Statutory: PF 12% of min(basic, ceiling); ESI 0.75% employee / 3.25% employer if gross ≤ ESI limit; PT if gross > ESI limit

**APIs**

| Method | Path |
|---|---|
| GET | `/api/payroll/my-payslips` |
| GET | `/api/payroll/ytd` |
| GET | `/api/payroll/payslips/{month}/pdf` |
| GET/PUT | `/api/payroll/salaries` and `/api/payroll/salaries/{userId}` |
| GET | `/api/payroll/runs?month=` |
| GET | `/api/payroll/history` |
| POST | `/api/payroll/runs/{month}/prepare` |
| PUT | `/api/payroll/runs/{month}/adjustments/{userId}` |
| POST | `/api/payroll/runs/{month}/approve` |
| POST | `/api/payroll/runs/{month}/pay` |
| GET | `/api/payroll/runs/{month}/export` |

**Tables:** `salary_structures`, `payroll_runs`, `payroll_lines`, `payroll_adjustments`, `expense_claims`, `attendance_records`, `company_settings`

Payslip PDF can stay in Angular for now, or the backend can generate it. Either way the API must return the line data.

---

### 3.17 Expenses — `ExpensesComponent`

**Categories:** Travel, Meals, Accommodation, Internet and phone, Training, Office supplies, Other  
**Statuses:** Pending, Approved, Rejected, Reimbursed, Withdrawn

**Rules:** Super Admin cannot claim; amount ₹1–₹5,00,000; date not future; within 90 days; description ≥ 5 characters.

**APIs:** `GET /api/expenses/mine`, `GET /api/expenses` (needs `employees.all`), `POST /api/expenses`, `POST /api/expenses/{id}/withdraw`, approve/reject via approvals.

**Tables:** `expense_claims`

No receipt upload exists on this screen today.

---

### 3.18 Tax declarations — `DeclarationsComponent`

Indian FY declaration: regime Old/New; 80C, rent, home loan interest, NPS, medical insurance.  
Statuses: Draft, Submitted, Approved, Returned.  
Caps (Old regime): 80C 150000, loan 200000, NPS 50000, medical 100000.  
HR with `payroll.manage` reviews. Return requires a note.

**APIs:** `GET/PUT /api/declarations/mine`, `POST /api/declarations/mine/submit`, `GET /api/declarations/review`, `POST /api/declarations/{userId}/approve|return`

**Tables:** `tax_declarations`

Payroll currently uses a fixed TDS amount on the salary structure. Declarations are **not** wired into payroll calculation yet.

---

### 3.19 Documents — `DocumentsComponent`

**Functionality**

- Folders: Personal, Company policies, Contracts
- Upload, preview (image/PDF/text), download, star, delete
- Search, sort (Newest, Oldest, Name, Largest), grid/list
- Max 25 MB; empty files rejected
- Super Admin cannot upload
- Only HR/Admin can add Company policies
- Visibility: owner, company policies, or `employees.manage`
- Delete: owner of non-policy file, or HR/Admin

**APIs**

| Method | Path |
|---|---|
| GET | `/api/documents?folder=&q=&sort=` |
| POST | `/api/documents` multipart `file` + `folder` |
| GET | `/api/documents/{id}/download` |
| GET | `/api/documents/{id}/preview` |
| POST | `/api/documents/{id}/star` |
| DELETE | `/api/documents/{id}` |

**Tables:** `documents`, `document_stars`  
**Storage:** filesystem or object storage, not Oracle BLOBs.

---

### 3.20 Chat — `ChatComponent`

**Functionality today (mostly in-memory)**

- Default group “All Company”
- Direct and group conversations
- Search, filter all/groups/direct
- Send text; Enter sends
- Attach any file up to 10 MB (name + size shown; file is **not** uploaded)
- Unread counts
- Start meeting from a conversation
- SignalR hooks exist but are off in development
- No persistence, no read receipts, no video upload pipeline, no online presence from the server

**APIs needed to make the existing UI real**

| Method | Path |
|---|---|
| GET | `/api/chat/conversations` |
| POST | `/api/chat/conversations/direct` `{ userId }` |
| POST | `/api/chat/conversations/group` `{ name, memberIds[] }` |
| GET | `/api/chat/conversations/{id}/messages` |
| POST | `/api/chat/conversations/{id}/messages` `{ text }` |
| POST | `/api/chat/conversations/{id}/attachments` multipart |
| POST | `/api/chat/conversations/{id}/read` |
| GET | `/api/chat/unread-count` |

**Realtime:** frontend currently expects SignalR (`ReceiveMessage`, `SendMessage`). Spring Boot typically uses WebSocket/STOMP. This needs a decision (see section 8).

**Tables:** `chat_conversations`, `chat_members`, `chat_messages`, `chat_attachments`, `chat_read_state`

Company isolation: users may only chat with people in the same company (Super Admin acting inside a switched company).

---

### 3.21 Meetings — `MeetingsComponent`

**Functionality**

- Schedule / edit / cancel meetings
- Fields: title, date, start, end, record flag, participants, location (Online / Conference room), recurring (Does not repeat / Daily / Weekly / Monthly), agenda, description
- Conflict check on overlapping times
- Calendar strip, search, status filter
- Join room: local camera/mic/screen share, in-call chat, recording to browser memory
- Recurring is stored but **not expanded** into future occurrences
- Recordings are not persisted after refresh
- In-call chat is hardcoded demo messages plus local sends

**APIs for persistence (the live room itself is a browser feature)**

| Method | Path |
|---|---|
| GET/POST | `/api/meetings` |
| PUT | `/api/meetings/{id}` |
| POST | `/api/meetings/{id}/cancel` |
| POST | `/api/meetings/{id}/join` |
| POST | `/api/meetings/{id}/complete` |
| GET | `/api/meetings/today` |

A full video SFU (multi-party calling across machines) is **not** implemented in the frontend. The current room is local preview only.

**Tables:** `meetings`, `meeting_participants`  
Optional later: `meeting_recordings`, `meeting_chat_messages`

---

### 3.22 Announcements — `AnnouncementsComponent`

Kinds: Announcement, Kudos. Text 5–500 characters. Like / unlike. Pin if `announcements.publish`. Filter All / Announcement / Kudos.

**APIs:** `GET /api/announcements?kind=`, `POST /api/announcements`, `POST /api/announcements/{id}/like`, `POST /api/announcements/{id}/pin`

**Tables:** `announcements`, `announcement_likes`

---

### 3.23 Notifications — `NotificationsComponent`

Per-user inbox: text, link, timestamp, read flag. Mark one / all read. Clear all. Filter All / Unread. Opening a notification navigates to `link`.

Created today by leave, regularization, expense, timesheet, payroll paid, assets, shifts, training, helpdesk, declarations, recruitment hire.

**APIs:** `GET /api/notifications`, `GET /api/notifications/unread-count`, `POST /api/notifications/{id}/read`, `POST /api/notifications/read-all`, `DELETE /api/notifications`

**Tables:** `notifications`

---

### 3.24 Helpdesk — `HelpdeskComponent`

Categories: HR, IT, Admin, Finance. Priority: Low, Normal, High. Title 5–180 characters.  
Ticket id format `T-101`, `T-102`, …  
SLA hours: High 8, Normal 24, Low 72.  
Agents (`employees.manage`) see all tickets; others see their own. Resolve button.  
UI filter includes “In progress”, but the service only stores Open / Resolved.

**APIs:** `GET /api/helpdesk/tickets?q=&status=`, `POST /api/helpdesk/tickets`, `POST /api/helpdesk/tickets/{id}/resolve`

**Tables:** `helpdesk_tickets`

---

### 3.25 Performance — `PerformanceComponent`

Employees add/update/delete own goals (title, due, progress 0–100).  
Managers review people in `scope()`: rating (UI) + comment. One review per person (latest replaces).

**APIs:** `GET/POST /api/performance/goals`, `PATCH/DELETE /api/performance/goals/{id}`, `GET /api/performance/team`, `PUT /api/performance/reviews/{userId}`

**Tables:** `performance_goals`, `performance_reviews`

---

### 3.26 Recruitment — `RecruitmentComponent`

Jobs: title, dept, location, openings, open/closed.  
Candidates: name, email, phone, source (Referral, Job portal, Website, Agency, Campus), job.  
Pipeline: Applied → Screening → Interview → Offer → Hired, plus Rejected.  
Interview date required before Interview. CTC required before Hired. Convert hired candidate into employee login.

**APIs:** jobs CRUD-ish, candidates CRUD-ish, stage move, reject, reconsider, convert to employee.

**Tables:** `job_openings`, `candidates`, `candidate_events`, `users`

---

### 3.27 Assets — `AssetsComponent`

Types: Laptop, Phone, Monitor, Access card, Furniture, Other.  
Statuses: Available, Assigned, Retired.  
HR adds, assigns, returns, retires. Employees see “My assets”.  
Exit is blocked while assets remain assigned.

**APIs:** `GET /api/assets`, `GET /api/assets/mine`, `POST /api/assets`, `POST /api/assets/{id}/assign`, `POST /api/assets/{id}/return`, `POST /api/assets/{id}/retire`

**Tables:** `assets`

---

### 3.28 Training — `TrainingComponent`

HR creates courses: title, description, due, mandatory, optional department.  
Employees mark complete. Audience is company-wide or one department.

**APIs:** `GET /api/training/mine`, `GET /api/training`, `POST /api/training`, `DELETE /api/training/{id}`, `POST /api/training/{id}/complete`

**Tables:** `training_courses`, `training_completions`

---

### 3.29 Surveys — `SurveysComponent`

HR creates survey: title, anonymous flag, questions of type rating or text.  
Employees submit once. HR views averages and text answers. Close survey.

**APIs:** `GET /api/surveys/open`, `POST /api/surveys`, `POST /api/surveys/{id}/responses`, `POST /api/surveys/{id}/close`, `GET /api/surveys/{id}/results`

**Tables:** `surveys`, `survey_questions`, `survey_responses`, `survey_answers`

Anonymous responses must not expose `userId` in results.

---

### 3.30 Analytics — `AnalyticsComponent`

Headcount, pending leave, average goal progress, average review rating.  
Breakdowns: people by status, department, role; leave days by type; leave outcomes; hiring pipeline.

**API:** `GET /api/analytics`  
**Tables:** reads from users, leave, goals, reviews, candidates

---

### 3.31 Reports — `ReportsComponent`

Eight CSV reports, permission-gated:

1. Employee directory — `employees.all`
2. Attendance summary (month) — `employees.all`
3. Leave balances — `employees.all`
4. Leave requests — `employees.all`
5. Payroll register (month) — `payroll.manage`
6. Expense claims — `employees.all`
7. Timesheet hours (month) — `employees.all`
8. Asset register — `employees.manage`

Also: preview, download, schedule Daily/Weekly/Monthly. Comment in code: scheduled email needs the backend. Today schedules run only when someone opens the Reports page.

**APIs:** `GET /api/reports/{key}?month=`, `GET /api/reports/{key}/export`, `GET/POST/DELETE /api/reports/schedules`, `GET /api/reports/history`

**Tables:** `report_schedules`, `report_snapshots` plus source module tables

---

### 3.32 Audit — `AuditComponent`

Company audit log: when, who, action, detail. Search and filter by person. CSV export. Cap 1000 rows in the demo.

Logged actions include company add/disable, user create/update, employee update, password change, role save/delete, department/designation changes, settings, salary, payroll, expenses, assets, timesheets, training, surveys, declarations.

**APIs:** `GET /api/audit?q=&userId=`, `GET /api/audit/export`  
**Tables:** `audit_logs`

---

## 4. Required backend functionalities (summary)

The backend must replace every `localStorage` / IndexedDB / in-memory operation with Oracle-backed APIs, and must **re-check** every business rule currently living in Angular services.

Priority groups:

1. **Platform:** auth, JWT, refresh, logout, password reset, company isolation, RBAC
2. **Core HR:** companies, users, employees, departments, designations, settings, profile
3. **Time:** attendance, regularizations, shifts, leave, timesheets, approvals
4. **Money:** payroll, expenses, tax declarations
5. **Workplace:** documents, chat, meetings, announcements, notifications, helpdesk
6. **Talent:** performance, recruitment, training, surveys, assets
7. **Insight:** dashboard, analytics, reports, audit

---

## 5. Required REST API catalog

Base URL to match the current Angular environment: `https://localhost:5001/api`  
(or we change `environment.ts` in Phase 15 — your choice).

All authenticated endpoints require `Authorization: Bearer <accessToken>`.  
Company id comes from the token (or Super Admin’s switched company), **never** from a client-supplied company id alone.

A full endpoint list is in section 3. Cross-cutting query params the backend should support even though the UI currently filters locally:

- `q` search
- `page`, `size` (UI can ignore paging at first)
- `sort`
- module filters already used on screen (`status`, `dept`, `roleId`, `kind`, `folder`, `month`, `week`)

---

## 6. Proposed Oracle tables

These are **proposals for Phase 1**. Detailed columns, types, indexes, and the ER diagram belong to Phase 3, after you approve this analysis.

Every business table except platform-level `companies` / Super Admin users carries `company_id`.

### Platform and security

| Table | Purpose |
|---|---|
| `companies` | Tenant: code, name, active |
| `users` | Login + employee profile fields used by the UI |
| `roles` | Built-in and custom roles |
| `permissions` | Catalog of permission keys |
| `role_permissions` | Many-to-many role ↔ permission |
| `refresh_tokens` | Refresh / logout invalidation |
| `password_reset_tokens` | Forgot password |
| `company_settings` | Work hours, grace, weekly off, PF/ESI/PT |
| `audit_logs` | Company audit trail |

### Organization and people

| Table | Purpose |
|---|---|
| `departments` | Name + optional head user |
| `designations` | Job titles |
| `employee_onboarding_tasks` | 5 checklist flags |
| `employee_offboarding` | Reason, last day, status |
| `employee_offboarding_tasks` | Exit checklist |

### Time

| Table | Purpose |
|---|---|
| `attendance_records` | One row per user per date |
| `attendance_regularizations` | Correction requests |
| `shifts` | Named shift definitions |
| `shift_roster` | User + date → shift |
| `leave_types` | Casual/Sick/Earned/Comp-off + quota |
| `leave_requests` | Applications and decisions |
| `projects` | Timesheet projects |
| `timesheets` | User + week header |
| `timesheet_lines` | Project hours for 7 days |

### Money

| Table | Purpose |
|---|---|
| `salary_structures` | Basic, HRA, other, TDS |
| `payroll_runs` | Month header: Draft/Approved/Paid |
| `payroll_lines` | Per-employee calculated amounts |
| `payroll_adjustments` | Bonus / deduction / note |
| `expense_claims` | Claims and reimbursement |
| `tax_declarations` | FY tax declaration |

### Workplace

| Table | Purpose |
|---|---|
| `documents` | File metadata |
| `document_stars` | Per-user stars |
| `chat_conversations` | Direct or group |
| `chat_members` | Participants |
| `chat_messages` | Text messages |
| `chat_attachments` | File metadata |
| `chat_read_state` | Unread tracking |
| `meetings` | Scheduled meetings |
| `meeting_participants` | Invitees |
| `announcements` | Feed posts |
| `announcement_likes` | Likes |
| `notifications` | User inbox |
| `helpdesk_tickets` | Support tickets |

### Talent and insight

| Table | Purpose |
|---|---|
| `performance_goals` | Goals |
| `performance_reviews` | Manager reviews |
| `job_openings` | Recruitment jobs |
| `candidates` | Applicants |
| `candidate_events` | Pipeline log |
| `assets` | Company assets |
| `training_courses` | Courses |
| `training_completions` | Who finished |
| `surveys` | Surveys |
| `survey_questions` | Questions |
| `survey_responses` | One response per user |
| `survey_answers` | Per-question answers |
| `report_schedules` | Scheduled reports |
| `report_snapshots` | Generated CSV history |

---

## 7. Database relationships (high level)

```
companies 1───* users
companies 1───* roles (custom); built-in roles may be global templates
roles *───* permissions          via role_permissions
users *───1 roles
users *───1 users                manager_id (self-reference)
companies 1───1 company_settings
companies 1───* departments
companies 1───* designations
departments *───1 users          head_id
users 1───* attendance_records
users 1───* attendance_regularizations
users 1───* leave_requests
leave_types 1───* leave_requests
users 1───* shift_roster *───1 shifts
users 1───* timesheets 1───* timesheet_lines *───1 projects
users 1───1 salary_structures
payroll_runs 1───* payroll_lines *───1 users
users 1───* expense_claims
users 1───* tax_declarations
users 1───* documents
chat_conversations 1───* chat_members *───1 users
chat_conversations 1───* chat_messages
meetings 1───* meeting_participants
users 1───* notifications
```

**Isolation rule:** a query for company A must never return company B rows. Super Admin may switch the active company; the server still checks that the caller is Super Admin.

**Oracle notes for later (Phase 3):** use `NUMBER` identity or sequences for keys; `VARCHAR2` for codes and statuses; `TIMESTAMP WITH TIME ZONE` for audit times; unique `(company_id, email)` on users; unique `(company_id, user_id, work_date)` on attendance; unique company `code`.

---

## 8. Recommended backend architecture

```
com.smarthrms
 ├── SmartHrmsApplication
 ├── config          Security, CORS, OpenAPI, JPA, WebSocket, file storage
 ├── security        JWT filter, token service, company context, permission evaluator
 ├── common          ApiResponse, exceptions, pagination, audit helper
 ├── auth
 ├── company
 ├── user
 ├── employee
 ├── organization
 ├── attendance
 ├── leave
 ├── shift
 ├── timesheet
 ├── approval
 ├── payroll
 ├── expense
 ├── declaration
 ├── document
 ├── chat
 ├── meeting
 ├── announcement
 ├── notification
 ├── helpdesk
 ├── performance
 ├── recruitment
 ├── asset
 ├── training
 ├── survey
 ├── analytics
 ├── report
 └── audit
```

Each module: `controller` → `service` → `repository` → `entity`, plus `dto`.

**Security**

- BCrypt passwords
- JWT access token (short life) + refresh token (stored, revocable)
- Method security with permission keys matching the frontend (`employees.manage`, `leave.approve`, …)
- Company context from the authenticated user
- CORS for Angular (`http://localhost:4200`)

**Files:** store on disk under a configured folder for development; metadata in Oracle.

**Schema:** development `ddl-auto=update` only after you approve Phase 3. Never `create` / `create-drop`. Flyway for production later.

**API docs:** springdoc OpenAPI / Swagger UI.

---

## 9. Missing information and unclear functionality

Please confirm these before Phase 2/3. I will not guess.

1. **API base URL.** Keep `https://localhost:5001/api` (needs HTTPS locally) or switch Angular to `http://localhost:8080/api`?
2. **Realtime chat.** Keep SignalR protocol, or change Angular to Spring WebSocket/STOMP in Phase 15?
3. **Microsoft login.** Implement Azure AD, or leave the button as “not set up”?
4. **Forgot password.** Is email sending required now (SMTP), or is a logged reset token enough for development?
5. **Leave weekends.** Leave day-count currently skips Saturday and Sunday only, while Settings can mark other weekly offs. Which rule should the backend use?
6. **Helpdesk “In progress”.** Add that status, or keep Open/Resolved only?
7. **Profile payslips tab.** Wire it to payroll APIs in Phase 15?
8. **Payslip PDF.** Keep jsPDF in Angular, or generate PDF on the server?
9. **Meetings video.** Persist schedule only, or also build a real multi-user video backend? The current room is local browser preview.
10. **Meeting recordings and chat attachments.** Persist files on the server?
11. **Report schedules.** Generate files on a server job, and should they be emailed?
12. **Tax declarations vs payroll.** Should approved declarations change TDS, or stay independent as they are now?
13. **Unused leftover screens** (`AdminDataService` model with username/industry). Ignore them and follow live `TenantService` screens?
14. **Oracle connection.** Please share host, port, service name/SID, and a development username when we reach Phase 4. Do not put the password in chat if you prefer environment variables.
15. **Seed data.** Recreate the current demo companies and users in Oracle for development?
16. **Employee id.** Profile shows `E101`, `E102` from list position. Store a real employee code, or keep generating it?
17. **Header search and notification bell.** Leave as non-functional UI, or add APIs?
18. **Scope of first backend slice.** After approval, Phase 2–6 would still follow your sequence. Confirm you want **all** live modules eventually, including recruitment, surveys, training, assets, timesheets, and meetings — not only the shorter list in the original brief.

---

## 10. What I need from you

Please review this Phase 1 document and reply with:

- **Approved**, or the corrections you want
- Answers to the open questions you care about (especially 1, 2, 5, 9, 13, 14)

I will **not** start Phase 2 (architecture documentation) or any Java code until you approve.
