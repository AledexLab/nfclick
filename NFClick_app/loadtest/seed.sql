-- psql -v n=1000000 -f seed.sql
TRUNCATE operations_table, tags_balance, reg_tags_table RESTART IDENTITY;

INSERT INTO reg_tags_table (tag_uid, user_email, user_phone, registration_date)
SELECT 'T' || lpad(i::text, 8, '0'),
       'user' || i || '@example.com',
       '+3584' || lpad(i::text, 8, '0'),
       now()
FROM generate_series(1, :n) AS i;

INSERT INTO tags_balance (tag_uid, tag_balance, last_change_date)
SELECT 'T' || lpad(i::text, 8, '0'), 1000, now()
FROM generate_series(1, :n) AS i;

ANALYZE;
