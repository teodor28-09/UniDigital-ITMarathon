CREATE TABLE enrollments (
    id          UUID      PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id  UUID      NOT NULL REFERENCES users(id),
    course_id   UUID      NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    enrolled_at TIMESTAMP NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_enrollment UNIQUE (student_id, course_id)
);

