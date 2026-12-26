# SmartHRMS backend

Spring Boot API for the Angular SmartHRMS app.

## Config

`src/main/resources/application.properties` reads Oracle settings from the environment. The password is never stored in this repo.

```
ORACLE_HOST=localhost
ORACLE_PORT=1521
ORACLE_SERVICE=FREEPDB1
ORACLE_USERNAME=PDBADMIN
ORACLE_PASSWORD=...
```

`spring.jpa.hibernate.ddl-auto=update`

## Run

From the repo root: `.\start-backend.ps1`

Or:

```powershell
$env:JAVA_HOME = "C:\Program Files\Java\jdk-27.0.1.1"
mvn spring-boot:run
```

- API: http://localhost:8080/api
- Swagger: http://localhost:8080/swagger-ui.html
- Chat socket: http://localhost:8080/ws

## Tests

```powershell
mvn test
```

Tests use the same Oracle schema and do not drop tables.
