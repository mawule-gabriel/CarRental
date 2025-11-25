ALTER TABLE account_verification_token
ALTER COLUMN created_at TYPE TIMESTAMP,
    ALTER COLUMN expires_at TYPE TIMESTAMP,
    ALTER COLUMN validated_at TYPE TIMESTAMP;
