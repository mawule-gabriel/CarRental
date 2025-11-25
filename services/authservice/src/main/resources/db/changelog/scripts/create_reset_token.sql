CREATE TABLE reset_token
(
    id           BIGSERIAL       NOT NULL,
    token        VARCHAR(255) NULL,
    user_id      BIGINT       NULL,
    created_at   DATE     NULL,
    expires_at   DATE     NULL,
    validated_at DATE     NULL,
    CONSTRAINT pk_reset_token PRIMARY KEY (id)
);

ALTER TABLE  reset_token
    ADD CONSTRAINT FK_RESETTOKEN_ON_USER FOREIGN KEY (user_id) REFERENCES "user" (id);

