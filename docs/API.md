# REST API Reference (`/api/v1`)

All endpoints return JSON (except document file streams) and use standard error payloads (`code`, `message`, `details`, `traceId`). Authentication uses signed `HttpOnly` cookie sessions (`nextstep_session`).

## Public
- `GET /api/v1/health` — Service health status.
- `GET /api/v1/opportunities` — Paginated published jobs (`q`, `location`, `type`, `level`, `sort`, `page`, `size`).
- `GET /api/v1/opportunities/{id}` — Published opportunity details.
- `GET /api/v1/companies` — Verified companies list.
- `GET /api/v1/companies/{id}/logo` — Publicly serves uploaded company logo bytes (`PNG`, `JPG`, or `WebP`).

## Authentication
- `POST /api/v1/auth/register` — Register as `CANDIDATE` or `EMPLOYER` (`ADMIN` self-registration forbidden).
- `POST /api/v1/auth/login` — Authenticate with BCrypt password verification and issue `HttpOnly` session cookie.
- `POST /api/v1/auth/logout` — Clear session cookie.
- `GET /api/v1/auth/me` — Current authenticated user profile.

## Candidate (`ROLE_CANDIDATE`)
- `GET /api/v1/candidate/profile` & `PUT /api/v1/candidate/profile` — Read/update candidate profile.
- `GET /api/v1/candidate/saved`, `PUT /api/v1/candidate/saved/{opportunityId}`, `DELETE /api/v1/candidate/saved/{opportunityId}` — Bookmark shortlist.
- `POST /api/v1/candidate/documents/cv` — Multipart upload (`file`, max 5 MB; validates `.pdf`/`.doc`/`.docx` + magic bytes).
- `GET /api/v1/candidate/documents/cv` & `GET /api/v1/candidate/documents` & `DELETE /api/v1/candidate/documents/{id}` — Manage private CVs.
- `GET /api/v1/candidate/applications`, `POST /api/v1/candidate/applications`, `POST /api/v1/candidate/applications/{id}/withdraw` — Submit (with duplicate active check), track timeline events, and withdraw.

## Authenticated Document Access & Reporting
- `GET /api/v1/documents/{id}/content` — Streams CV bytes only to document owner, `ADMIN`, or an `EMPLOYER` owning an opportunity that the applicant applied to with this CV.
- `POST /api/v1/reports` — Report suspicious/inaccurate job listings (`FR-CAN-07`).

## Employer (`ROLE_EMPLOYER`)
- `GET /api/v1/employer/company` & `PUT /api/v1/employer/company` — Manage company profile & verification status.
- `POST /api/v1/employer/company/logo` & `DELETE /api/v1/employer/company/logo` — Upload or remove company image/logo (`PNG`, `JPG`, `WebP`, max 2 MB, magic-byte validated).
- `GET /api/v1/employer/opportunities`, `POST /api/v1/employer/opportunities`, `PATCH /api/v1/employer/opportunities/{id}`, `PATCH /api/v1/employer/opportunities/{id}/status`, `DELETE /api/v1/employer/opportunities/{id}` — Publish, edit, close, and delete owned roles.
- `GET /api/v1/employer/applications` & `PATCH /api/v1/employer/applications/{id}/status` — Review applicants & advance stages (`SUBMITTED`, `IN_REVIEW`, `INTERVIEW`, `HIRED`, `REJECTED`) with audit notes.

## Admin (`ROLE_ADMIN`)
- `GET /api/v1/admin/metrics` — Platform activity counts.
- `GET /api/v1/admin/users` & `PATCH /api/v1/admin/users/{id}/status` — List users and suspend/activate accounts.
- `GET /api/v1/admin/companies` & `PATCH /api/v1/admin/companies/{id}/verification` — Verify/reject employer companies with audit checks.
- `GET /api/v1/admin/opportunities`, `PATCH /api/v1/admin/opportunities/{id}/status`, & `PATCH /api/v1/admin/opportunities/{id}/featured` — Moderate job statuses and featured visibility.
- `GET /api/v1/admin/reports` & `PATCH /api/v1/admin/reports/{id}` — Resolve/dismiss candidate reports.
