# NextStep — Cambodia Career Platform (Full-Stack)

A full-stack Vue 3 + TypeScript + Java 21 Spring Boot platform helping students, fresh graduates, job seekers, and verified employers in Cambodia move across the career journey:

**Discover → Prepare → Apply → Track → Get Hired**

## Stack
- **Frontend**: Vue 3 (Composition API, `<script setup lang="ts">`), TypeScript, Vite, Vue Router, Pinia, Tailwind CSS v4, `@heroui/styles`, Lucide Vue icons
- **Backend**: Java 21, Spring Boot 4 (`webmvc`, `security`, `data-jpa`, `validation`, `flyway`), BCrypt + signed `HttpOnly` cookie JWT
- **Database**: PostgreSQL 16 (via `docker-compose.yml` + `postgres` profile) or zero-Docker local H2 file DB (`dev` profile)
- **Docs**: See `docs/PRD.md`, `docs/FRD.md`, `docs/ARCHITECTURE.md`, `docs/DATA-MODEL.md`, and `docs/API.md`

## Quick Start (Zero-Docker Local Dev)

### 1. Start the Spring Boot API (`http://localhost:8085`)
```bash
cd backend
./mvnw spring-boot:run
```
*(Runs with the default `dev` profile using Flyway migrations and an embedded H2 PostgreSQL-mode database stored under `backend/storage/`.)*

### 2. Start the Frontend (`http://localhost:5173`)
```bash
npm install
npm run dev
```
Vite proxies `/api/*` automatically to `http://127.0.0.1:8085` (override via `VITE_API_TARGET`).

## Quick Start with PostgreSQL (Docker Compose)
```bash
cp .env.example .env
docker compose up -d
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

## Checks & Tests
```bash
# Frontend unit tests, type-check, and production build
npm test
npm run type-check
npm run build

# Backend integration tests
cd backend && ./mvnw test
```
