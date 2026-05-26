CREATE TABLE IF NOT EXISTS identity.user_account (
    id UUID PRIMARY KEY,
    email VARCHAR(255) NOT NULL UNIQUE,
    display_name VARCHAR(150) NOT NULL,
    password_hash VARCHAR(120) NOT NULL,
    status VARCHAR(32) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL
);

CREATE TABLE IF NOT EXISTS identity.user_role (
    user_id UUID NOT NULL,
    role_name VARCHAR(40) NOT NULL,
    granted_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (user_id, role_name),
    CONSTRAINT fk_identity_user_role_user
        FOREIGN KEY (user_id) REFERENCES identity.user_account (id)
);

CREATE TABLE IF NOT EXISTS identity.refresh_token (
    id UUID PRIMARY KEY,
    user_id UUID NOT NULL,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    issued_at TIMESTAMP WITH TIME ZONE NOT NULL,
    revoked_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT fk_identity_refresh_token_user
        FOREIGN KEY (user_id) REFERENCES identity.user_account (id)
);

CREATE INDEX IF NOT EXISTS idx_identity_refresh_token_user_id ON identity.refresh_token (user_id);
CREATE INDEX IF NOT EXISTS idx_identity_refresh_token_expires_at ON identity.refresh_token (expires_at);
