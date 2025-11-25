CREATE TABLE  "user"
(   id          BIGSERIAL       NOT NULL,
    first_name  VARCHAR(255) NULL,
    last_name   VARCHAR(255) NULL,
    password    VARCHAR(255) NULL,
    full_name   VARCHAR(255) NULL,
    email       VARCHAR(255) NULL,
    is_enabled  BOOLEAN       NOT NULL,
    is_verified BOOLEAN       NOT NULL,
    created_at  DATE        NULL,
    deleted_at  DATE         NULL,
    updated_at  DATE         NULL,
    is_password_reset_required BOOLEAN NULL,
    temporary_password_expires_at DATE  NULL,
    role_id    BIGINT ,
    CONSTRAINT pk_user PRIMARY KEY (id)
);

ALTER TABLE "user"
ADD CONSTRAINT  fK_user_on_role FOREIGN KEY  (role_id) REFERENCES "role" (id)