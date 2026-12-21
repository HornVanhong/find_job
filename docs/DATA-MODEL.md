# Initial Data Model

## Tables
- users(id, email, password_hash, role, status, created_at, updated_at)
- candidate_profiles(user_id, full_name, phone, location, headline, summary)
- educations(id, candidate_id, institution, degree, field_of_study, start_date, end_date)
- skills(id, name, normalized_name)
- candidate_skills(candidate_id, skill_id, proficiency)
- experiences(id, candidate_id, company, title, description, start_date, end_date)
- companies(id, owner_user_id, name, slug, description, website, location, verification_status)
- opportunities(id, company_id, title, description, type, location, salary_min, salary_max, status, deadline, created_at)
- opportunity_skills(opportunity_id, skill_id, required_level)
- applications(id, opportunity_id, candidate_id, cv_document_id, cover_letter, status, applied_at)
- application_events(id, application_id, actor_user_id, old_status, new_status, note, created_at)
- documents(id, owner_user_id, storage_key, original_name, mime_type, size_bytes, created_at)
- saved_opportunities(candidate_id, opportunity_id, created_at)
- reports(id, reporter_user_id, opportunity_id, reason, description, status, created_at)

## Important constraints
- Unique users.email.
- Unique companies.slug.
- Prevent duplicate applications for the same candidate and opportunity.
- Add indexes for opportunity status, location, type, deadline, and application lookup.
- Store CV metadata in PostgreSQL and file bytes in private object storage.
- Avoid exposing private documents via public URLs.
