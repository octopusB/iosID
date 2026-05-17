-- Run this once on an existing iosid database before requiring password login.
-- New databases created by Hibernate already get these columns/constraints from the User entity.

ALTER TABLE users
    MODIFY username VARCHAR(64) NOT NULL,
    MODIFY password_hash VARCHAR(120) NULL;

-- Existing users created by the old code may have no password hash. They will be
-- asked to set their password on first login by the compatibility code in AuthService.
-- Keep password_hash nullable during rollout, then run the statement below after
-- all legacy users have logged in at least once:
--
-- ALTER TABLE users MODIFY password_hash VARCHAR(120) NOT NULL;

ALTER TABLE users
    ADD CONSTRAINT uk_users_username UNIQUE (username);

ALTER TABLE users
    ADD CONSTRAINT uk_users_phone UNIQUE (phone);
