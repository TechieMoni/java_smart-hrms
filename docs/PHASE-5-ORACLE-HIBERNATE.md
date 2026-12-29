# SmartHRMS — Phase 5: Oracle and Hibernate

**Date:** 27 December 2026

Connection values come from environment variables. The password is not stored in source files.

```
jdbc:oracle:thin:@${ORACLE_HOST:localhost}:${ORACLE_PORT:1521}/${ORACLE_SERVICE:FREEPDB1}
```

`spring.jpa.hibernate.ddl-auto=update`

Development creates missing tables and columns. It does not drop tables or data. `create` and `create-drop` are not used.
