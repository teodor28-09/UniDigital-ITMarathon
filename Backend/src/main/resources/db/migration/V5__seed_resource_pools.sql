INSERT INTO resource_pool (type, total_amount, allocated_amount)
VALUES
    ('TOKEN', 0, 0),
    ('VPS',   0, 0)
ON CONFLICT (type) DO NOTHING;

