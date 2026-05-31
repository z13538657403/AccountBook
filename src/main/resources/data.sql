-- System default expense categories
INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (1, 'Food & Dining', 'EXPENSE', 'utensils', 1, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (2, 'Transportation', 'EXPENSE', 'car', 2, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (3, 'Shopping', 'EXPENSE', 'shopping-bag', 3, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (4, 'Housing', 'EXPENSE', 'home', 4, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (5, 'Entertainment', 'EXPENSE', 'film', 5, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (6, 'Healthcare', 'EXPENSE', 'heart', 6, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (7, 'Education', 'EXPENSE', 'book', 7, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (8, 'Utilities', 'EXPENSE', 'zap', 8, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (9, 'Other Expense', 'EXPENSE', 'more-horizontal', 99, true, null, NOW(), NOW());

-- System default income categories
INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (10, 'Salary', 'INCOME', 'briefcase', 1, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (11, 'Freelance', 'INCOME', 'laptop', 2, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (12, 'Investment', 'INCOME', 'trending-up', 3, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (13, 'Gift', 'INCOME', 'gift', 4, true, null, NOW(), NOW());

INSERT INTO categories (id, name, type, icon, sort_order, is_default, user_id, created_at, updated_at)
VALUES (14, 'Other Income', 'INCOME', 'more-horizontal', 99, true, null, NOW(), NOW());

-- Reset sequence
SELECT setval('categories_id_seq', (SELECT MAX(id) FROM categories));
