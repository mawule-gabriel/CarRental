-- Add new columns to outlet table
ALTER TABLE outlet
    ADD COLUMN IF NOT EXISTS branch_code VARCHAR(10);
ALTER TABLE outlet
    ADD COLUMN IF NOT EXISTS contact_phone VARCHAR(20);
ALTER TABLE outlet
    ADD COLUMN IF NOT EXISTS manager_name VARCHAR(100);
ALTER TABLE outlet
    ADD COLUMN IF NOT EXISTS status VARCHAR(20) DEFAULT 'active';

-- Update existing records with default values
UPDATE outlet
SET branch_code   = CONCAT(UPPER(SUBSTRING(name, 1, 2)), LPAD(outletid::text, 3, '0')),
    contact_phone = 'Not provided',
    manager_name  = 'Not provided',
    status        = 'active'
WHERE branch_code IS NULL;


ALTER TABLE outlet
    ALTER COLUMN branch_code SET NOT NULL;
ALTER TABLE outlet
    ALTER COLUMN contact_phone SET NOT NULL;
ALTER TABLE outlet
    ALTER COLUMN manager_name SET NOT NULL;
ALTER TABLE outlet
    ALTER COLUMN status SET NOT NULL;

-- Add unique constraint for branch_code
ALTER TABLE outlet
    ADD CONSTRAINT uk_outlet_branch_code UNIQUE (branch_code);