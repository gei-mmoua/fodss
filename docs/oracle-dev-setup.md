# Oracle Developer Setup

This document describes a minimal developer setup for Oracle-based local development.

Prerequisites
-------------
- Oracle XE 18c/19c installed locally or access to a shared Oracle dev instance.
- `sqlplus` or Oracle SQL Developer for applying scripts.
- Java JDK (match project Java version).

Quick start (Oracle XE)
------------------------
1. Install Oracle XE from Oracle's download site.
2. Create a user/schema for FODSS:

```sql
CREATE USER fodss IDENTIFIED BY fodss;
GRANT CONNECT, RESOURCE TO fodss;
```

3. Run Liquibase to apply initial changelog (requires Liquibase CLI):

```bash
liquibase --defaultsFile=liquibase.properties update
```

Notes
-----
- Use `liquibase.properties` in the repository root to point to `jdbc:oracle:thin:@localhost:1521:XE` and developer credentials.
- If using a shared Oracle instance, request a test schema and update `liquibase.properties` accordingly.
