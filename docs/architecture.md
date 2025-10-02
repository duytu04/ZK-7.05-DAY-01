# Architecture Overview

The Dynamic Document Workflow solution consists of three deployable layers:
1. Spring Boot REST backend (docflow-be).
2. ZK 7 MVVM web client (docflow-zk).
3. Angular utility console (docflow-ng).

## Backend
The backend exposes a JSON REST API secured with HTTP Basic auth. It uses Spring Boot 3, Spring Security, Spring Data JPA and Flyway. PostgreSQL stores domain data; attachments are persisted on the filesystem. Key services include:
- DocumentService orchestrating CRUD, attachment management and history capture.
- WorkflowService enforcing approve, forward and reject transitions.
- NotificationService persisting inbox messages per user.

### Data Model
- app_user: platform users with roles EMPLOYEE or LEADER.
- document: master record for outgoing or incoming correspondence.
- attachment: metadata for uploaded files referencing storage path.
- document_history: append-only timeline describing every action.
- notification: pending alerts shown in the UI.

Flyway migration V1__init.sql creates the schema and seeds demo accounts.

## ZK Frontend
docflow-zk is a classic line-of-business UI built with ZK 7 MVVM. Each ZUL view binds to a ViewModel class that calls the REST API via ApiClient (java.net.http). Highlights:
- LoginVM performs basic authentication and stores the Basic header in the session.
- MainLayoutVM drives navigation between dashboard, document views and notification centre.
- DocumentListVM handles paging, filtering and modal dialogs.
- DocumentDetailVM feeds the reusable workflowTimeline component to display history.
- DocumentFormVM enables runtime selection of handlers and multi-file upload.

A custom component (WorkflowTimeline) renders the document history entries as a vertical timeline.

## Angular Companion
docflow-ng provides a lightweight dashboard and uploader mainly for demos. It consumes the same REST API using fetch-enabled HttpClient. The StatsComponent shows live counts while UploaderComponent demonstrates multipart submissions.

## Integration Flow
1. User authenticates via ZK login (HTTP Basic propagated to API).
2. Document operations call REST endpoints, persisting via JPA repositories.
3. History entries are created atomically alongside status changes.
4. Notifications are stored for recipients and surfaced in the UI.
5. Angular console can upload new documents or visualise summary statistics.
