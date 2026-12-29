# SmartHRMS — Phase 6: Authentication, JWT, RBAC

**Date:** 27 December 2026

Login is company code + email + password. Passwords are stored as BCrypt hashes.

Successful login returns an access JWT and a refresh token. Refresh tokens are stored hashed.

Roles and permissions match the live Angular catalog in `rbac.ts`, including action keys such as `leave.approve` and `payroll.manage`.

Seeded accounts are listed in the root README.
