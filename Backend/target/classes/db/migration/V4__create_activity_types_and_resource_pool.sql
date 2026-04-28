CREATE TABLE activity_types (
    id             UUID         PRIMARY KEY DEFAULT gen_random_uuid(),
    name           VARCHAR(100) NOT NULL UNIQUE,
    tokens_required INT          NOT NULL CHECK (tokens_required > 0),
    is_active      BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at     TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at     TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE TABLE resource_pool (
    id               UUID        PRIMARY KEY DEFAULT gen_random_uuid(),
    type             VARCHAR(20) NOT NULL UNIQUE,  -- TOKEN | VPS
    total_amount     BIGINT      NOT NULL CHECK (total_amount >= 0),
    allocated_amount BIGINT      NOT NULL DEFAULT 0 CHECK (allocated_amount >= 0),
    created_at       TIMESTAMP   NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP   NOT NULL DEFAULT NOW()
);

