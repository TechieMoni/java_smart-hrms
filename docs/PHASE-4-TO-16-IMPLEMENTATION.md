# SmartHRMS — Phases 4 to 16: Implementation

**Date:** 27 December 2026  
**Depends on:** Phases 1–3  
**Status:** Implemented and verified on 27 December 2026. Approval gates were lifted by the instruction to continue through every phase. Oracle tests: 3 passed. Angular login, leave, employees, payroll salaries, remaining menus, employee organization, Globex isolation, and Super Admin companies were checked in the browser.

This document records what was built after the schema design. The Angular layout and styles were left unchanged. Screens now read and write through the Spring Boot API.

## Phase 4–5. Project and Oracle

- Maven project: `backend/`
- Spring Boot 4.2.1, Java 27
- Oracle JDBC via environment variables `ORACLE_HOST`, `ORACLE_PORT`, `ORACLE_SERVICE`, `ORACLE_USERNAME`, `ORACLE_PASSWORD`
- Hibernate `ddl-auto=update` only
- Files stored under `backend/uploads/`; metadata in Oracle

## Phase 6. Auth, JWT, RBAC

- `POST /api/auth/login`, refresh, logout, me, switch-company, forgot-password, reset-password
- Passwords hashed with BCrypt
- JWT access token, hashed refresh token
- Permissions match the live Angular `rbac.ts` keys
- Seeded demo companies and users on first empty database

## Phase 7–9. Companies, people, organization

- Companies, users, roles, settings, audit
- Employees, onboarding, offboarding, profile
- Departments and designations
- Company isolation on every company-scoped query

## Phase 10–12. Attendance, leave, payroll

- Check-in / check-out, month view, regularizations
- Leave apply, cancel, approve, reject, balances, calendar
- Shifts and weekly roster
- Salary structures, payroll prepare / approve / pay
- PF, ESI, PT, LOP and approved expense reimbursement follow the Angular formulas
- A preparer cannot approve their own run

## Phase 13–14. Workplace, talent, reports

- Documents on disk, chat REST + STOMP `/topic/chat/{id}`
- Meetings, announcements, notifications, helpdesk
- Performance, recruitment, assets, training, surveys
- Tax declarations independent of payroll TDS
- Dashboard, analytics, CSV reports, schedules

## Phase 15. Angular integration

Necessary frontend changes, without layout redesign:

- `environment.ts` / `environment.prod.ts` point at `http://localhost:8080/api` and `/ws`
- `ApiService` sends the JWT
- Session restore on startup
- Feature services keep an in-memory cache hydrated after login
- Remaining screens (chat, meetings, documents, announcements, training, surveys, recruitment, performance, reports, declarations, analytics, shifts) now call the API

## Phase 16. Tests, Postman, run docs

- Oracle integration tests in `backend/src/test/java/com/smarthrms/SmartHrmsApiTest.java`
- Postman collection in `postman/SmartHRMS.postman_collection.json`
- Run scripts: `start-backend.ps1`, `start-frontend.ps1`
- Root `README.md`

## Run

See the root `README.md`. Do not commit `ORACLE_PASSWORD`.
