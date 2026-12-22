# NextStep — Cambodia Career & Readiness Platform

NextStep is a full-stack career discovery, readiness, and recruitment platform built for students, fresh graduates, job seekers, and verified employers in Cambodia.

Instead of treating hiring as a basic job list, NextStep guides candidates and employers across a structured five-stage journey:

**Discover → Prepare → Apply → Track → Get Hired**

---

## Core Capabilities

### Candidates, Students & Fresh Graduates
- **Opportunity Discovery (`/jobs`)**: Search and filter internships, entry-level roles, full-time openings, and remote/hybrid positions across Cambodia with **Cards** and **Split Inspector** views, keyboard shortcuts (`/` or `⌘K`), and saved shortlists.
- **5-Stage Career Journey (`/journey`)**: Role preparation guidance, transparent readiness criteria before applying, and structured milestone checklists.
- **CV Workspace (`/cv`)**: Upload, validate, preview, and store PDF CVs (up to 5 MB) with instant confirmation feedback and one-click attach during applications.
- **Job Applications & Tracking (`/applications`)**: Apply directly to verified openings, track live status stages (`SUBMITTED` → `IN_REVIEW` → `INTERVIEW` → `HIRED` / `REJECTED`), withdraw applications, and jump directly to employer **Telegram HR** links or **Google Maps** interview locations when provided.

### Employers (`/employer`)
- **Employer SaaS Portal**: Dedicated dashboard with company banner branding, verification status, active role overview, and applicant pipeline metrics.
- **Job CRUD & Candidate Reachability**: Publish, edit, close, or delete opportunities with compensation ranges, readiness criteria, direct Telegram contact links (`t.me/...`), and Google Maps interview location links.
- **Applicant Review**: Filter applicants, preview submitted PDF CVs, leave review notes, and advance or update application statuses.
- **Company Branding**: Upload, preview, and remove custom company logos stored via the backend API.
- **Hiring Analytics**: Interactive **ApexCharts** dashboards tracking candidate pipeline funnel stages, role reachability (Telegram & interview map coverage), and applicants per job.

### Platform Moderation (`/admin`)
- **Trust & Verification Console**: Review company verification requests, approve or reject employer verification with notes, toggle featured sample/live listings, moderate candidate safety reports, manage user accounts, and monitor platform breakdowns with **ApexCharts**.

---

## Tech Stack

| Layer | Technologies |
| --- | --- |
| **Frontend** | Vue 3 (`<script setup lang="ts">`), TypeScript, Vite 6, Vue Router, Pinia, Tailwind CSS v4, `@heroui/styles`, ApexCharts, Lucide Vue icons |
| **Backend** | Java 21, Spring Boot 4 (`webmvc`, `security`, `data-jpa`, `validation`, `flyway`), BCrypt password hashing, signed `HttpOnly` cookie JWT (`nextstep_session`) |
| **Database** | PostgreSQL 16 (Docker Compose / `postgres` profile) or zero-Docker embedded H2 PostgreSQL-mode database (`dev` profile) |
| **Migrations** | Flyway (`V1__initial_schema.sql` through `V4__opportunity_map_url.sql`) |

---

## Routes

| Route | View | Purpose |
| --- | --- | --- |
| `/` | `HomeView.vue` | Platform landing page, hero job search, featured opportunities, student pathways, and verification trust standards |
| `/jobs` | `JobsView.vue` | Full career catalog with workspace sidebar presets, location/type/level filters, and Split Inspector |
| `/journey` | `JourneyView.vue` | Interactive 5-stage career readiness guide |
| `/cv` | `MyCvView.vue` | PDF CV upload, validation, and preview workspace |
| `/applications` | `ApplicationsView.vue` | Submitted applications tracker with stage history, Telegram contact, and interview map links |
| `/auth` | `AuthView.vue` | Sign In / Create Account workspace |
| `/employer` | `EmployerPortalView.vue` | Employer portal for managing jobs, applicants, company logo, and hiring analytics |
| `/admin` | `AdminPortalView.vue` | Admin trust, company verification, job moderation, and safety report console |

---

## Project Structure

```text
nextstep-career-platform/
├── src/
│   ├── api/                 # Typed REST API client & auth/CSRF helpers
│   ├── components/          # Reusable UI, Aceternity/HeroUI elements, modals, ApexChart wrapper
│   ├── data/                # Clearly labeled sample opportunities & readiness data
│   ├── router/              # Vue Router configuration
│   ├── stores/              # Pinia stores (auth, opportunities, CV, applications)
│   ├── types/               # TypeScript domain interfaces
│   ├── utils/               # Validation helpers (CVs, logos, Telegram & Google Maps links)
│   └── views/               # Page-level views for public, candidate, employer, and admin routes
├── tests/                   # Frontend unit tests (`node --test`)
├── backend/
│   ├── src/main/java/       # Spring Boot API controllers, services, security, entities
│   └── src/main/resources/  # Spring profiles (`dev`, `postgres`) & Flyway SQL migrations (`V1`–`V4`)
├── docs/                    # PRD, FRD, Architecture, Data Model, API, and Roadmap
├── docker-compose.yml       # PostgreSQL 16 service for local full-stack development
└── .env.example             # Sample environment variables template
```

---

## Quick Start

### Option 1: Zero-Docker Local Development (Default `dev` Profile)

1. **Start the Spring Boot API** (`http://localhost:8085`):
   ```bash
   cd backend
   ./mvnw spring-boot:run
   ```
   The default `dev` profile runs Flyway migrations automatically against a local H2 file database (`backend/storage/nextstep-dev`) with H2 Console available at `/h2-console`.

2. **Start the Frontend** (`http://localhost:5173`):
   ```bash
   npm install
   npm run dev
   ```
   Vite automatically proxies `/api/*` requests to `http://127.0.0.1:8085` (override target via `VITE_API_TARGET`).

### Option 2: PostgreSQL 16 via Docker Compose

1. Create a local `.env` from `.env.example` and update values as needed:
   ```bash
   cp .env.example .env
   ```
2. Start PostgreSQL 16:
   ```bash
   docker compose up -d
   ```
3. Run the backend with the `postgres` profile:
   ```bash
   cd backend
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
   ```

---

## Environment Variables (`.env.example`)

| Variable | Default | Description |
| --- | --- | --- |
| `POSTGRES_DB` | `nextstep` | PostgreSQL database name |
| `POSTGRES_USER` | `nextstep` | PostgreSQL username |
| `POSTGRES_PASSWORD` | — | PostgreSQL password for local Docker setup |
| `POSTGRES_PORT` | `5432` | Host port mapped to PostgreSQL |
| `SPRING_PROFILES_ACTIVE` | `dev` | Active Spring Boot profile (`dev` or `postgres`) |
| `SERVER_PORT` | `8085` | Backend HTTP port |
| `NEXTSTEP_JWT_SECRET` | — | Secret used to sign session JWT cookies (use 32+ random characters in production) |
| `NEXTSTEP_CORS_ORIGINS` | `http://localhost:*,http://127.0.0.1:*` | Allowed CORS origin patterns |
| `NEXTSTEP_STORAGE_DIR` | `./storage/documents` | Directory for uploaded CVs and company logos |
| `NEXTSTEP_COOKIE_SECURE` | `false` | Set to `true` when serving over HTTPS |

---

## Verification & Testing

```bash
# Run frontend unit tests (application validation, CV, logo, Telegram & Google Maps link helpers)
npm test

# Type-check Vue & TypeScript sources
npm run type-check

# Build production frontend bundle
npm run build

# Run backend Spring Boot tests
cd backend && ./mvnw test
```

---

## Documentation

- [Product Requirements (`docs/PRD.md`)](docs/PRD.md)
- [Functional Requirements (`docs/FRD.md`)](docs/FRD.md)
- [System Architecture (`docs/ARCHITECTURE.md`)](docs/ARCHITECTURE.md)
- [Data Model (`docs/DATA-MODEL.md`)](docs/DATA-MODEL.md)
- [API Reference (`docs/API.md`)](docs/API.md)
- [Roadmap (`docs/ROADMAP.md`)](docs/ROADMAP.md)
