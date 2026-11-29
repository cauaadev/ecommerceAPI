CREATE TABLE users (
    id         VARCHAR(16)  COLLATE utf8mb4_bin NOT NULL,
    name       VARCHAR(120) NOT NULL,
    email      VARCHAR(160) NOT NULL,
    created_at DATETIME(6)  NOT NULL,
    CONSTRAINT pk_users PRIMARY KEY (id),
    CONSTRAINT uk_users_email UNIQUE (email)
);
