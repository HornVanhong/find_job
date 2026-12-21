# Functional Requirements — NextStep

## Roles
- GUEST: browse public jobs and companies.
- CANDIDATE: manage profile, save jobs, apply, track applications.
- EMPLOYER: manage company profile, publish jobs, review applications.
- ADMIN: moderate users, companies, jobs, and reports.

## Candidate
- FR-CAN-01: Register and sign in.
- FR-CAN-02: Create and edit profile, education, skills, and experience.
- FR-CAN-03: Browse, search, and filter opportunities.
- FR-CAN-04: Save opportunities.
- FR-CAN-05: Submit an application with CV and optional cover letter.
- FR-CAN-06: View application status and timeline.
- FR-CAN-07: Report suspicious listings.

## Employer
- FR-EMP-01: Create company profile.
- FR-EMP-02: Submit company verification information.
- FR-EMP-03: Create, edit, close, and list job posts.
- FR-EMP-04: View applicants for owned job posts.
- FR-EMP-05: Update application stages and send candidate notifications.

## Admin
- FR-ADM-01: Review employer verification requests.
- FR-ADM-02: Approve, reject, hide, or archive job posts.
- FR-ADM-03: Review reports and take moderation actions.
- FR-ADM-04: View platform activity metrics.

## Non-functional requirements
- Responsive and accessible user interface.
- Secure authentication and role-based authorization.
- Validate all input on both client and server.
- Store uploaded CVs privately and serve them through authorized access.
- Audit important employer/admin actions.
- Use pagination for listing and applicant endpoints.
- Do not expose personal candidate information to unauthorized users.
