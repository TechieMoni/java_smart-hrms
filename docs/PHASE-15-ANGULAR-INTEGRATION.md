# SmartHRMS — Phase 15: Angular integration

**Date:** 27 December 2026

The Angular 17 app keeps its existing screens, layout, and styles. The change is the data source.

## Environment

- Development and production API: `http://localhost:8080/api`
- Chat socket: `http://localhost:8080/ws`

## Session

Login posts company code, email, and password. The JWT is stored in `smart_hrms_session`. On reload, `APP_INITIALIZER` calls `/auth/me` and hydrates company data.

## Services now backed by the API

Auth, tenant, settings, leave, attendance, notifications, audit, payroll, expenses, helpdesk, assets, timesheets, meetings, chat, documents, announcements, training, surveys, recruitment, performance, declarations, shifts, reports, analytics.

## Screens

Components still render the same templates. Mutations that used to write to `localStorage` now await the API and refresh the cache.

Microsoft sign-in remains unimplemented, matching the live frontend.

CORS allows both `http://localhost:4200` and `http://127.0.0.1:4200`, because the frontend start script serves on `127.0.0.1`.

Payroll summary cards now bind rupee amounts. The original template used arrow functions inside interpolations, which Angular cannot compile, so those cards showed the source text.

Auth, tenant, talent, and workplace services resolve each other lazily so Angular can bootstrap without a circular dependency.

Any signed-in company member can load the company directory, so organization, chat, and meetings still have names for employees. Super Admin company cards use the API `userCount` because the tenant cache only holds the currently selected company.
