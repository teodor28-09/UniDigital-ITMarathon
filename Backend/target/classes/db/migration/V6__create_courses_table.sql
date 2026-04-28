CREATE TABLE courses (
    id                    UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    name                  VARCHAR(150) NOT NULL,
    description           TEXT,
    professor_id          UUID         NOT NULL REFERENCES users(id),
    max_students          INT          NOT NULL CHECK (max_students > 0),
    tokens_per_student    BIGINT       NOT NULL DEFAULT 0 CHECK (tokens_per_student >= 0),
    vps_per_student       BIGINT       NOT NULL DEFAULT 0 CHECK (vps_per_student >= 0),
    -- set by admin when allocating resources; 10% buffer for professor extra approvals
    professor_extra_tokens BIGINT      NOT NULL DEFAULT 0,
    professor_extra_vps    BIGINT      NOT NULL DEFAULT 0,
    status                VARCHAR(30)  NOT NULL DEFAULT 'PENDING_RESOURCES',
    created_at            TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at            TIMESTAMP    NOT NULL DEFAULT NOW()
);

