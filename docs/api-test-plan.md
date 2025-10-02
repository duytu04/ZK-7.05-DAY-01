# API Test Plan

This plan covers the main backend capabilities. Run the commands from an HTTP client such as REST Client for VS Code (`tests/api-smoke.http`), Postman, or curl.

## 1. Authentication / Session
- `GET /api/auth/me` (employee & leader) – verify credentials and role.

## 2. Reference Data
- `GET /api/users` – ensure active users are returned.
- `GET /api/dashboard/summary` – counts by type & status.

## 3. Notifications
- `GET /api/notifications` – list inbox items.
- `POST /api/notifications/{id}/read` – flip `readFlag`.

## 4. Documents Lifecycle
1. **Search**: `GET /api/documents?page=0&size=10` (optional filters type/status/assignee/keyword).
2. **Create**: `POST /api/documents` (multipart with `document` JSON + optional attachments). Validations differ for `INCOMING` vs `OUTGOING`.
   - Expected: status `PENDING`, assignee default to creator (if no assignee supplied), history entry with action `CREATED`.
3. **Detail**: `GET /api/documents/{id}` – check fields, attachments, timeline.
4. **Forward**: `POST /api/documents/{id}/forward` (leader) – provide `targetUserId`.
   - Expected: status `IN_PROGRESS`, history entry `FORWARDED`, notification to target user.
5. **Approve**: `POST /api/documents/{id}/approve` (leader) – remark required.
   - Expected: status `APPROVED`, history entry `APPROVED`, notification to creator.
6. **Reject**: `POST /api/documents/{id}/reject` (leader) – remark required.
   - Expected: status `REJECTED`, notification to creator. (Khi test duyệt và từ chối, nên tạo 2 văn bản riêng).

## 5. Attachments
- Sau khi tạo, `GET /api/documents/{id}` trả về metadata file.
- `GET /api/attachments/{attachmentId}` tải nội dung.

## 6. Expected Users
Flyway seed sẵn:
- employee / password (ROLE_EMPLOYEE)
- leader / password (ROLE_LEADER)

## 7. Automation
- `tests/api-smoke.http` – script chạy tuần tự cho REST Client (cập nhật các placeholder `{{docId}}`, `{{attachmentId}}`, `targetUserId`).
- Có thể import vào Postman và chạy như collection.

## 8. Troubleshooting
- 401/403 → sai tài khoản hoặc phân quyền.
- 400 khi tạo/chuyển tiếp → thiếu field bắt buộc (recipient/sender/targetUserId).
- 404 → sai id tài nguyên.
- 500 → xem log tại console `docflow-be`.
