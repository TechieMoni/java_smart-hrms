# SmartHRMS — Phase 3: Oracle Schema and ER Diagram

**Status:** Implemented after Phase 2. Hibernate `ddl-auto=update` creates these tables.  
**Database:** `FREEPDB1` / user `PDBADMIN`  
**Date:** 27 December 2026

## How to read this

- A **table** is a spreadsheet in Oracle.
- A **primary key (PK)** uniquely identifies one row.
- A **foreign key (FK)** points to a row in another table.
- `company_id` is the company stamp. Almost every business table has it so Acme India cannot see Globex data.

IDs are UUID strings (`VARCHAR2(36)`), matching the frontend’s string ids.

## ER diagram (core)

```mermaid
erDiagram
  COMPANIES ||--o{ USERS : employs
  COMPANIES ||--|| COMPANY_SETTINGS : has
  COMPANIES ||--o{ ROLES : owns
  ROLES ||--o{ ROLE_PERMISSIONS : grants
  PERMISSIONS ||--o{ ROLE_PERMISSIONS : used_by
  USERS }o--|| ROLES : assigned
  USERS }o--o| USERS : reports_to
  COMPANIES ||--o{ DEPARTMENTS : has
  COMPANIES ||--o{ DESIGNATIONS : has
  DEPARTMENTS }o--o| USERS : headed_by
  USERS ||--o{ ATTENDANCE_RECORDS : clocks
  USERS ||--o{ LEAVE_REQUESTS : applies
  LEAVE_TYPES ||--o{ LEAVE_REQUESTS : typed
  USERS ||--o{ SHIFT_ROSTER : rostered
  SHIFTS ||--o{ SHIFT_ROSTER : used
  USERS ||--o| SALARY_STRUCTURES : paid_by
  PAYROLL_RUNS ||--o{ PAYROLL_LINES : contains
  USERS ||--o{ PAYROLL_LINES : receives
  CHAT_CONVERSATIONS ||--o{ CHAT_MEMBERS : includes
  CHAT_CONVERSATIONS ||--o{ CHAT_MESSAGES : stores
  USERS ||--o{ NOTIFICATIONS : receives
```

## Tables

### Platform

| Table | PK | Important columns | FKs |
|---|---|---|---|
| `companies` | id | code UK, name, active | |
| `permissions` | perm_key | label, category | |
| `roles` | id | company_id nullable, name, built_in | companies |
| `role_permissions` | role_id + perm_key | | roles, permissions |
| `users` | id | company_id, email, password_hash, role_id, manager_id, employee_code, active, status | companies, roles, users |
| `refresh_tokens` | id | user_id, token_hash, expires_at, revoked | users |
| `password_reset_tokens` | id | user_id, token_hash, expires_at, used | users |
| `company_settings` | company_id | work_start, work_end, grace, weekly_off, pf, esi, pt | companies |
| `leave_types` | id | company_id, name, quota | companies |
| `audit_logs` | id | company_id, user_id, action, detail, at | companies, users |

Unique: `companies.code`, `(users.company_id, users.email)`, `(users.company_id, users.employee_code)`.

### People

| Table | PK | Notes |
|---|---|---|
| `departments` | id | company_id, name, head_user_id |
| `designations` | id | company_id, name |
| `employee_onboarding_tasks` | id | user_id, task_index, done |
| `employee_offboarding` | user_id | reason, last_day, completed |
| `employee_offboarding_tasks` | id | user_id, task_index, done |

### Time

| Table | PK | Unique |
|---|---|---|
| `attendance_records` | id | company_id + user_id + work_date |
| `attendance_regularizations` | id | |
| `shifts` | id | company_id + name |
| `shift_roster` | id | company_id + user_id + work_date |
| `leave_requests` | id | |
| `projects` | id | company_id + code |
| `timesheets` | id | company_id + user_id + week_start |
| `timesheet_lines` | id | timesheet_id + project_id |

### Money

| Table | PK |
|---|---|
| `salary_structures` | user_id |
| `payroll_runs` | id, unique company_id + month |
| `payroll_lines` | id |
| `payroll_adjustments` | id, unique run + user |
| `expense_claims` | id |
| `tax_declarations` | id, unique user + fy |

### Workplace and talent

`documents`, `document_stars`, `chat_conversations`, `chat_members`, `chat_messages`, `chat_attachments`, `chat_read_state`, `meetings`, `meeting_participants`, `announcements`, `announcement_likes`, `notifications`, `helpdesk_tickets`, `performance_goals`, `performance_reviews`, `job_openings`, `candidates`, `candidate_events`, `assets`, `training_courses`, `training_completions`, `surveys`, `survey_questions`, `survey_responses`, `survey_answers`, `report_schedules`, `report_snapshots`.

## Isolation rule

Every query for business data includes `company_id = :currentCompany`. Super Admin may switch company only after the server confirms the Super Admin role.

## Hibernate

Development uses `spring.jpa.hibernate.ddl-auto=update`.  
Never `create` or `create-drop`. Existing tables and data are not dropped.
