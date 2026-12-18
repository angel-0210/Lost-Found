-- =====================================================================
-- CAMPUS LOST & FOUND MANAGEMENT SYSTEM
-- Seed Data Script
-- Inserts standard system categories.
-- Note: As per project guidelines, no fake students or items are seeded.
-- =====================================================================

USE campus_lost_found;

INSERT INTO categories (category_name) VALUES
    ('Electronics'),
    ('ID Cards'),
    ('Books and Notes'),
    ('Bags'),
    ('Keys'),
    ('Accessories'),
    ('Clothing'),
    ('Other')
ON DUPLICATE KEY UPDATE category_name = VALUES(category_name);

