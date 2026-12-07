
CREATE TABLE app_role (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE app_user_role (
    user_id UUID NOT NULL,
    role_id BIGINT NOT NULL,

    PRIMARY KEY (user_id, role_id),

    CONSTRAINT fk_user_role_user
        FOREIGN KEY (user_id)
        REFERENCES app_user(id)
        ON DELETE CASCADE,

    CONSTRAINT fk_user_role_role
        FOREIGN KEY (role_id)
        REFERENCES app_role(id)
        ON DELETE CASCADE
);

-- Initial application roles
INSERT INTO app_role (name)
VALUES
    ('ADMIN'),
    ('FACULTY'),
    ('STUDENT'),
    ('PARENT');

CREATE INDEX idx_app_user_role_role
    ON app_user_role(role_id);
