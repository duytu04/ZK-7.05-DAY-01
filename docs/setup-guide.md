# Setup Guide

## 1. Database
1. Install Docker or a local PostgreSQL instance.
2. Docker option: move into the docker directory and execute docker compose up -d to launch PostgreSQL on port 5432.
3. Manual option: create database docflow with user docflow (password docflow) and execute the SQL script docflow-be/src/main/resources/db/migration/V1__init.sql.

## 2. Backend (docflow-be)
1. Ensure Java 17+ and Maven are installed.
2. In the docflow-be folder run the command mvn spring-boot:run.
3. The REST API listens on http://localhost:8080 and exposes Swagger UI at /swagger-ui/index.html.

## 3. ZK Frontend (docflow-zk)
1. Build the application with mvn clean package.
2. Deploy the generated WAR to Tomcat or run java -jar target/dependency/webapp-runner.jar target/docflow-zk-*.war.
3. Open http://localhost:8080/docflow and sign in using employee/password or leader/password.

## 4. Angular Utility (docflow-ng)
1. Install dependencies via npm install.
2. Launch the development server with npm start (defaults to http://localhost:4200).
3. Override the target API by defining window.__DOCFLOW_API__ in index.html when needed.

## 5. File Storage
Attachments are persisted in the uploads directory relative to the backend process. Change the location by editing app.storage.attachments in docflow-be/src/main/resources/application.yml. Ensure the directory exists and is writable.

## 6. Running Tests
Backend: execute mvn test under docflow-be.
Angular: execute npm test under docflow-ng (requires ChromeHeadless).
ZK module currently relies on interactive verification.

## 7. Useful Endpoints
- GET /api/documents: paginated listing with filters.
- POST /api/documents: create document with multipart body.
- POST /api/documents/{id}/approve|reject|forward: workflow actions.
- GET /api/dashboard/summary: statistics for dashboard widgets.
- GET /api/notifications: notifications for the logged-in user.

## 8. Troubleshooting
- Database connection errors: review datasource URL and credentials in application.yml.
- File upload failures: confirm the uploads directory exists and grants write permission.
- CORS issues from Angular: CorsConfig permits all origins; restart backend after modifying configuration.
