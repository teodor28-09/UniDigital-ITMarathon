CREATE TABLE student_resource_balances (
    id            UUID   PRIMARY KEY DEFAULT gen_random_uuid(),
    student_id    UUID   NOT NULL REFERENCES users(id),
    course_id     UUID   NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    token_balance BIGINT NOT NULL DEFAULT 0 CHECK (token_balance >= 0),
    vps_balance   BIGINT NOT NULL DEFAULT 0 CHECK (vps_balance >= 0),
    CONSTRAINT uq_student_balance UNIQUE (student_id, course_id)
);
