CREATE TABLE token_consumption_logs (
    id               UUID      PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id       UUID      NOT NULL REFERENCES users(id),
    course_id        UUID      NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    activity_type_id UUID      NOT NULL REFERENCES activity_types(id),
    quantity         INT       NOT NULL CHECK (quantity > 0),
    tokens_consumed  BIGINT    NOT NULL CHECK (tokens_consumed > 0),
    created_at       TIMESTAMP NOT NULL DEFAULT NOW()
);
