CREATE TABLE task (
    id BIGSERIAL PRIMARY KEY,
    statement TEXT NOT NULL,
    order_number INT,
    type INT,
    course_id BIGINT,
    CONSTRAINT fk_course FOREIGN KEY (course_id) REFERENCES course(id)
);