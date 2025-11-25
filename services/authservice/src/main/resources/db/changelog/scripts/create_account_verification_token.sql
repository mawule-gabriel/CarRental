CREATE TABLE account_verification_token
(
    id           BIGSERIAL       NOT NULL,
    token        VARCHAR(255) NULL,
    user_id      BIGINT       NULL,
    created_at   DATE     NULL,
    expires_at   DATE     NULL,
    validated_at DATE     NULL,
    CONSTRAINT pk_accountverificationtoken PRIMARY KEY (id)
);

ALTER TABLE account_verification_token
    ADD CONSTRAINT FK_ACCOUNTVERIFICATIONTOKEN_ON_USER FOREIGN KEY (user_id) REFERENCES "user" (id);
