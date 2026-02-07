CREATE TABLE task_option (
    id BIGSERIAL PRIMARY KEY,
    option_text VARCHAR(255) NOT NULL,
    is_correct BOOLEAN NOT NULL,
    task_id BIGINT NOT NULL,
    CONSTRAINT fk_task_option_task
        FOREIGN KEY (task_id)
        REFERENCES task(id)
);