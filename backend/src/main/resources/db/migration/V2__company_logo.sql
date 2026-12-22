ALTER TABLE companies ADD COLUMN logo_storage_key VARCHAR(255);
ALTER TABLE companies ADD COLUMN logo_mime_type VARCHAR(100);
ALTER TABLE companies ADD COLUMN logo_updated_at TIMESTAMP WITH TIME ZONE;
