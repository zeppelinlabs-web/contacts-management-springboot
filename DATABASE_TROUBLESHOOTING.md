# Database Troubleshooting

This document records the PostgreSQL connection problems encountered while running the Contacts application and how they were resolved.

## 1. Connection refused on localhost

### Error

```text
Connection to localhost:5432 refused
```

### Cause

The application was using the local profile fallback configuration:

```text
jdbc:postgresql://localhost:5432/contacts
```

Spring Boot does not automatically load a `.env` file.

### Resolution

The application was configured to import `.env`:

```yaml
spring:
  config:
    import: optional:file:./.env[.properties]
```

The `.env` file must be located in the project root, beside `pom.xml`.

## 2. Invalid JDBC URL

### Error

```text
JDBC URL invalid port number
Driver org.postgresql.Driver claims to not accept jdbcUrl
```

### Cause

The raw Neon connection string was placed into a JDBC URL property with credentials in this format:

```text
jdbc:postgresql://username:password@host/database
```

The PostgreSQL JDBC driver does not accept that user-info format in this configuration.

### Resolution

Use a JDBC URL with credentials as query parameters:

```env
DB_URL=jdbc:postgresql://host/database?sslmode=require&user=username&password=password
```

Do not commit the real password to source control.

## 3. Password authentication failed

### Error

```text
password authentication failed for user 'neondb'
```

### Cause

The username in the connection configuration did not match the Neon database user. The application was attempting to authenticate with `neondb` instead of the owner username supplied by Neon.

### Resolution

Use the exact username and password from the Neon connection details. The final connection string uses the correct user in the `user` query parameter.

If credentials have been exposed, rotate the password in Neon and update the local `.env` file.

## 4. Unable to determine Hibernate dialect

### Error

```text
Unable to determine Dialect without JDBC metadata
```

### Cause

This was a secondary error. Hibernate could not read database metadata because the JDBC connection had already failed.

### Resolution

Fix the PostgreSQL connection first. Hibernate can detect PostgreSQL automatically once a valid connection is available. The explicit dialect configuration was removed.

## 5. Undefined JDBC metadata in the startup log

### Log output

```text
Database JDBC URL [undefined/unknown]
Database driver: undefined/unknown
Database version: 14.0
```

### Meaning

This is informational when the application uses HikariCP's configured `DataSource`. The `Database version` value confirms that Hibernate successfully reached PostgreSQL. It is not itself a connection failure.

## Current configuration

The application reads the database URL from `.env`:

```env
DB_URL=jdbc:postgresql://host/database?sslmode=require&user=username&password=password
SERVER_PORT=8080
```

The real `.env` file is excluded by `.gitignore`.

Start the application with:

```powershell
.\mvnw.cmd spring-boot:run
```

Then open:

```text
http://localhost:8080/
```

The API is available at:

```text
http://localhost:8080/api/contacts
```
