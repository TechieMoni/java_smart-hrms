# SmartHRMS — Phase 16: Testing and delivery

**Date:** 27 December 2026

## Tests

`backend/src/test/java/com/smarthrms/SmartHrmsApiTest.java` runs against Oracle and checks:

- Acme admin login, `/auth/me`, dashboard, employees
- Globex admin cannot read an Acme employee
- Employee check-in and leave apply
- Bad password is rejected

Browser checks on 27 December 2026: Acme admin login, leave apply, employees, payroll salaries, remaining menus; employee organization; Globex users isolated to `@globex.com`; Super Admin companies list.

Run with `mvn test` from `backend/` after `ORACLE_PASSWORD` is set.

## Postman

Import `postman/SmartHRMS.postman_collection.json`. Login Acme admin stores the JWT.

## Delivery

- Backend: `.\start-backend.ps1`
- Frontend: `.\start-frontend.ps1`
- App: http://127.0.0.1:4200 or http://localhost:4200
- Swagger: http://localhost:8080/swagger-ui.html
