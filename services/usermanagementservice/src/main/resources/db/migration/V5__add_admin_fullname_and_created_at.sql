-- Add adminFullName column to company table
ALTER TABLE company ADD COLUMN IF NOT EXISTS admin_full_name VARCHAR(255);

-- Add createdAt column to businessverification table
ALTER TABLE businessverification ADD COLUMN IF NOT EXISTS created_at TIMESTAMP;

-- Update existing records to set default values for createdAt
UPDATE businessverification SET created_at = updated_at WHERE created_at IS NULL;