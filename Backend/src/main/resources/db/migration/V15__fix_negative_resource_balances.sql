-- Fix any negative VPS balances caused by corrupted dev/test data
UPDATE student_resource_balances
SET vps_balance = 0
WHERE vps_balance < 0;

-- Fix resource pools where allocated_amount exceeds total_amount
-- (happens when courses were allocated before admin set the pool total)
UPDATE resource_pool
SET total_amount = allocated_amount
WHERE allocated_amount > total_amount;

