# Dynamic Document Workflow

Dynamic multi-tier solution demonstrating a document workflow built with Spring Boot (REST backend), ZK 7 MVVM (line-of-business console) and an Angular companion dashboard.

## Highlights
- Dynamic workflow: create, approve, forward or reject outgoing/incoming documents with full history trail.
- ZK 7 MVVM UI: responsive ZUL views, modal action dialogs and a reusable timeline component for workflow history.
- REST backend: Spring Boot 3, Security (HTTP Basic), JPA/Flyway, attachment storage, notification delivery and dashboard statistics.
- Angular utilities: lightweight dashboard plus uploader illustrating API consumption from a SPA.
- Docker ready: docker-compose for PostgreSQL and Dockerfiles for both Java applications.

## Repository Layout
- docflow-be — Spring Boot backend
- docflow-zk — ZK 7 MVVM web application
- docflow-ng — Angular companion dashboard
- docker — docker-compose and database bootstrap assets
- docs — architecture and setup notes

## Prerequisites
- Java 17 or newer
- Maven 3.9 or newer
- Node.js 18 or newer (for the Angular utilities)
- Docker (optional, for containerised setup)

## Backend (docflow-be)
  cd docflow-be
  mvn spring-boot:run
Default configuration expects PostgreSQL on jdbc:postgresql://localhost:5432/docflow using user/password docflow.
Flyway seeds demo users employee/password and leader/password.
Attachments are stored under the local uploads/ directory (configurable via app.storage.attachments).

## ZK Frontend (docflow-zk)
  cd docflow-zk
  mvn clean package
  java -jar target/dependency/webapp-runner.jar target/docflow-zk-*.war
Use your preferred Servlet container or build the provided Docker image (docker build -t docflow-zk .).
Configure the REST endpoint via the web.xml init parameter docflow.api.base (defaults to http://localhost:8080).

## Angular Console (docflow-ng)
  cd docflow-ng
  npm install
  npm start
Calls the REST API at http://localhost:8080/api by default (override via window.__DOCFLOW_API__).

## Dockerised Quick Start
  cd docker
  docker compose up -d
This boots PostgreSQL 15 with the docflow database; start backend and frontend apps against it.

## Documentation
- docs/architecture.md – system context, service interactions and schema overview.
- docs/setup-guide.md – environment preparation and walkthrough instructions.

## Roadmap Ideas
- Harden authentication with JWT/OAuth2 single sign-on.
- Richer routing rules and SLA monitoring per document type.
- Email and push notification channels.
- Full-text search backed by PostgreSQL tsvector or Elastic.
