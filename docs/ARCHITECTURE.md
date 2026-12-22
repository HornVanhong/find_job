# Technical Architecture

## Initial approach
Use a modular monolith for the backend. Split services only when scale and operational needs justify it.

## Frontend
- Vue 3 Composition API
- TypeScript
- Vite
- Vue Router
- Pinia
- Tailwind CSS
- Axios (add when backend integration begins)

## Backend (Java 21 + Spring Boot modular monolith in `backend/`)
- Java 21+
- Spring Boot (`webmvc`, `security`, `data-jpa`, `validation`, `flyway`)
- PostgreSQL 16 (`postgres` profile via `docker-compose.yml`) + H2 PostgreSQL-mode fallback (`dev` profile)
- Signed `HttpOnly` cookie JWT authentication + BCrypt password hashing
- Private filesystem CV storage (`nextstep.storage.documents-dir`) with MIME + magic-byte validation and owner/applicant authorization
- Frontend integration via Vite `/api` proxy and typed `fetch` API client (`src/api/client.ts`)

## Suggested backend modules
- identity
- candidate
- employer
- company
- opportunity
- application
- document
- moderation
- notification
- recommendation

## API conventions
- Prefix: `/api/v1`
- JSON request/response
- ISO-8601 timestamps in UTC
- Pagination: `page`, `size`, `sort`
- Standard error response with `code`, `message`, `details`, `traceId`

## Security baseline
- Enforce authorization on the backend.
- Hash passwords with an adaptive password hashing algorithm.
- Use secure, HttpOnly cookies for browser sessions where appropriate.
- Validate file type, size, and content for uploads.
- Rate-limit login, registration, and application endpoints.
- Keep secrets out of source control.
