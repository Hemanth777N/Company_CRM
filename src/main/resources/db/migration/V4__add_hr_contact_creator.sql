-- Track which application user created each HR contact.
ALTER TABLE hr_contacts
ADD COLUMN IF NOT EXISTS created_by_user_id BIGINT;

ALTER TABLE hr_contacts
ADD CONSTRAINT fk_hr_contacts_created_by_user
FOREIGN KEY (created_by_user_id)
REFERENCES users(id)
ON DELETE SET NULL
ON UPDATE CASCADE;

CREATE INDEX IF NOT EXISTS idx_hr_contacts_created_by_user_id
ON hr_contacts(created_by_user_id);
