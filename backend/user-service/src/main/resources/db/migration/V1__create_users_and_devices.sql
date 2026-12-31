CREATE TABLE users
(
    id                 UUID         NOT NULL,
    email              VARCHAR(254) NOT NULL,
    password_hash      VARCHAR(255) NOT NULL,
    first_name         VARCHAR(100) NOT NULL,
    last_name          VARCHAR(100) NOT NULL,
    date_of_birth      DATE         NOT NULL,
    country            VARCHAR(2)   NOT NULL,
    theme              VARCHAR(255) NOT NULL,
    preferred_currency VARCHAR(3)   NOT NULL,
    language           VARCHAR(5)   NOT NULL,
    created_at         TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uq_users_email UNIQUE (email)
);

CREATE TABLE devices
(
    id                UUID         NOT NULL,
    user_id           UUID         NOT NULL,
    platform          VARCHAR(255) NOT NULL,
    push_token        VARCHAR(255) NOT NULL,
    device_name       VARCHAR(255) NOT NULL,
    last_connected_at TIMESTAMPTZ,
    created_at        TIMESTAMPTZ  NOT NULL,
    CONSTRAINT pk_devices PRIMARY KEY (id),
    CONSTRAINT fk_devices_user FOREIGN KEY (user_id) REFERENCES users (id) ON DELETE CASCADE,
    CONSTRAINT uq_devices_user_name UNIQUE (user_id, device_name)
);

CREATE INDEX idx_devices_user_id ON devices (user_id);
