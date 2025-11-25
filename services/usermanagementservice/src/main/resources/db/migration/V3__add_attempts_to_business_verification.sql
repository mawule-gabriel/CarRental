-- Add attempts column to businessverification table
ALTER TABLE businessverification ADD COLUMN IF NOT EXISTS attempts INT DEFAULT 1;

-- Add updated_at column to businessverification table if it doesn't exist
ALTER TABLE businessverification ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP;

-- Update existing records to set default values
UPDATE businessverification SET attempts = 1 WHERE attempts IS NULL;
UPDATE businessverification SET updated_at = NOW() WHERE updated_at IS NULL;