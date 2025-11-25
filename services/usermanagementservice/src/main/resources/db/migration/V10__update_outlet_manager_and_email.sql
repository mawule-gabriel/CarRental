-- Add outlet email column
ALTER TABLE outlet
    ADD COLUMN IF NOT EXISTS outlet_email VARCHAR (255);

-- Make manager_name nullable by dropping NOT NULL constraint
ALTER TABLE outlet
    ALTER COLUMN manager_name DROP NOT NULL;

-- Update existing records to set default email if needed
UPDATE outlet
SET outlet_email = 'Not provided'
WHERE outlet_email IS NULL;

-- Make outlet_email NOT NULL after setting defaults
ALTER TABLE outlet
    ALTER COLUMN outlet_email SET NOT NULL;