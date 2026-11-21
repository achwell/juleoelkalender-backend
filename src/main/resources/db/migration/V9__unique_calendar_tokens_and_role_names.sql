ALTER TABLE calendar_token
    ADD CONSTRAINT uq_calendar_token_token UNIQUE (token);

ALTER TABLE role
    ADD CONSTRAINT uq_role_name UNIQUE (name);
