# SmartHRMS

Multi-company HRMS with the existing Angular 17 frontend and a Spring Boot + Oracle backend.

## What changed

The Angular screens keep the same layout and styles. Data now comes from `http://localhost:8080/api` instead of browser storage. Login uses JWT. Chat uses REST plus STOMP on `/ws`.

## Prerequisites

- JDK 27
- Maven 3.9+
- Node.js and npm
- Oracle Database with service `FREEPDB1`
- User environment variable `ORACLE_PASSWORD`

Optional: `ORACLE_HOST`, `ORACLE_PORT`, `ORACLE_SERVICE`, `ORACLE_USERNAME`.

Do not put the database password in source files.

## Run

1. Start the backend:

```powershell
.\start-backend.ps1
```

2. Start the frontend:

```powershell
.\start-frontend.ps1
```

3. Open `http://127.0.0.1:4200` or `http://localhost:4200`.

API docs: `http://localhost:8080/swagger-ui.html`

Hibernate is set to `ddl-auto=update`. Tables are created or extended. They are never dropped.

## Demo accounts

| Company code | Email | Password | Role |
|---|---|---|---|
| platform | super@smarthrms.com | Super@123 | Super Admin |
| acme-india | admin@acme.com | Admin@123 | Company Admin |
| acme-india | hr@acme.com | Hr@12345 | HR Manager |
| acme-india | manager@acme.com | Manager@123 | Manager |
| acme-india | employee@acme.com | Employee@123 | Employee |
| globex | admin@globex.com | Admin@123 | Company Admin |

## Tests

```powershell
cd backend
$env:JAVA_HOME = "C:\Program Files\Java\jdk-27.0.1.1"
$env:ORACLE_PASSWORD = [System.Environment]::GetEnvironmentVariable("ORACLE_PASSWORD","User")
mvn test
```

Tests run against the same Oracle schema. They do not drop tables.

## Postman

Import `postman/SmartHRMS.postman_collection.json`. Set `baseUrl` to `http://localhost:8080/api`. Login stores the JWT in the `token` collection variable.

## Docs

Phase notes are in `docs/`.
