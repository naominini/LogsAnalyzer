ALTER TABLE log_files
    ADD COLUMN user_id BIGINT;

ALTER TABLE log_files
    ADD CONSTRAINT fk_log_files_user
        FOREIGN KEY (user_id) REFERENCES users(id);