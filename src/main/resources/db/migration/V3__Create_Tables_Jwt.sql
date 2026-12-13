CREATE TABLE permissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    description VARCHAR(45) NOT NULL
);

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id BIGINT NOT NULL,
    user_name VARCHAR(45) NOT NULL,
    password VARCHAR(255) NOT NULL,
   account_non_expired BIT(1) NOT NULL DEFAULT b'1',
    account_non_locked BIT(1) NOT NULL DEFAULT b'1',
    credentials_non_expired BIT(1) NOT NULL DEFAULT b'1',
    enabled BIT(1) NOT NULL DEFAULT b'1',
    creation_date DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT uk_users_username UNIQUE (user_name),

    CONSTRAINT fk_users_employee
        FOREIGN KEY (employee_id)
        REFERENCES employees(id)
);

CREATE TABLE user_permission (
    user_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,

    PRIMARY KEY (user_id, permission_id),

    CONSTRAINT fk_users_permissions_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_users_permissions_permission
        FOREIGN KEY (permission_id)
        REFERENCES permissions(id)
);