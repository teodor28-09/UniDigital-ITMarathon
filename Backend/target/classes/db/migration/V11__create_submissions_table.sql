CREATE TABLE submissions (
    id                UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id        UUID         NOT NULL REFERENCES users(id),
    course_id         UUID         NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    original_filename VARCHAR(255) NOT NULL,
    stored_filename   VARCHAR(255) NOT NULL UNIQUE,
    content_type      VARCHAR(100),
    size              BIGINT       NOT NULL,
    created_at        TIMESTAMP    NOT NULL DEFAULT NOW()
);
