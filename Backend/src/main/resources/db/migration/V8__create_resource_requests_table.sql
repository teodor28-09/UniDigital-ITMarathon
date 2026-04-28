CREATE TABLE resource_requests (
    id               UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    course_id        UUID        NOT NULL REFERENCES courses(id),
    student_id       UUID        NOT NULL REFERENCES users(id),
    resource_type    VARCHAR(20) NOT NULL,
    amount_requested BIGINT      NOT NULL CHECK (amount_requested > 0),
    status           VARCHAR(30) NOT NULL DEFAULT 'PENDING',
    professor_note   TEXT,
    created_at       TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP   NOT NULL DEFAULT NOW()
);

