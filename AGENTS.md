# Agent / Contributor Instructions

## Product context
This repository is the NextStep career platform. Its core promise is to help people discover opportunities, prepare for them, apply, and track progress. It is not just a job board.

## Working rules
1. Read `docs/PRD.md`, `docs/FRD.md`, and relevant architecture docs before implementing product features.
2. Keep the first release focused on the MVP. Do not add speculative features without updating requirements.
3. Use Vue 3 Composition API and TypeScript for frontend code.
4. Keep components small and accessible; use semantic HTML and keyboard-friendly controls.
5. Keep mock data clearly identified. Never present mock listings as real job vacancies.
6. Do not add secrets, real personal data, or credentials to the repository.
7. Enforce authorization on the backend; frontend route guards are not security boundaries.
8. Add or update tests for behavior changes.
9. Run `npm run type-check` and `npm run build` before declaring frontend work complete.
10. Document API and data-model changes in `docs/`.

## Definition of done
- Requirements are satisfied.
- Loading, empty, error, and success states are handled.
- Responsive layout works on mobile and desktop.
- Type checking and production build pass.
- Security and privacy implications are considered.
