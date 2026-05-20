-- Campus Second-hand Trading Platform Initial Data
-- Database: campus_trade

USE campus_trade;

-- =============================================
-- 1. Admin & Test Users
-- Password for all users: 123456 (BCrypt encoded)
-- =============================================
INSERT INTO t_user (username, password, email, phone, avatar, credit_score, role) VALUES
('admin',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'admin@campus.edu', '13800000000', NULL, 100, 'ADMIN'),
('user1',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'user1@campus.edu', '13800000001', NULL, 95,  'USER'),
('user2',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'user2@campus.edu', '13800000002', NULL, 90,  'USER'),
('user3',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'user3@campus.edu', '13800000003', NULL, 100, 'USER'),
('user4',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'user4@campus.edu', '13800000004', NULL, 85,  'USER'),
('user5',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iKTVKIUi', 'user5@campus.edu', '13800000005', NULL, 100, 'USER');

-- =============================================
-- 2. Sample Goods (all ON_SALE across categories)
-- Categories match: BOOK / ELECTRONICS / LIFESTYLE / OTHER
-- =============================================
INSERT INTO t_goods (title, category, description, `condition`, price, images, status, seller_id, view_count) VALUES
('Calculus Textbook 7th Edition',       'BOOK',        'Almost new, no marks or highlights',              'LIKE_NEW', 45.00,  '["https://placehold.co/300x200/EEE/555?text=Calculus"]',      'ON_SALE', 1, 120),
('Giant Escape 3 Bicycle',              'OTHER',       'Used for one semester, well maintained',            'GOOD',     350.00, '["https://placehold.co/300x200/EEE/555?text=Bicycle"]',       'ON_SALE', 1, 85),
('Mechanical Keyboard - Cherry MX',     'ELECTRONICS', 'Red switches, RGB backlight, used 3 months',        'LIKE_NEW', 280.00, '["https://placehold.co/300x200/EEE/555?text=Keyboard"]',      'ON_SALE', 2, 210),
('Data Structures & Algorithms in Java','BOOK',        'International edition, some pencil notes',          'GOOD',     30.00,  '["https://placehold.co/300x200/EEE/555?text=DS%26Algo"]',    'ON_SALE', 2, 56),
('LED USB Desk Lamp',                   'LIFESTYLE',   'Brightness adjustable, flexible arm',              'NEW',      25.00,  '["https://placehold.co/300x200/EEE/555?text=Lamp"]',         'ON_SALE', 3, 44),
('Midea Electric Fan',                  'ELECTRONICS', 'Quiet operation, remote control included',          'GOOD',     60.00,  '["https://placehold.co/300x200/EEE/555?text=Fan"]',          'ON_SALE', 3, 33),
('Nike Air Force 1 Sneakers',           'LIFESTYLE',   'Size 42, worn twice',                              'GOOD',     350.00, '["https://placehold.co/300x200/EEE/555?text=Sneakers"]',     'ON_SALE', 4, 168),
('Oxford English-Chinese Dictionary',   'BOOK',        'Oxford Advanced, brand new',                       'NEW',      55.00,  '["https://placehold.co/300x200/EEE/555?text=Dictionary"]',   'ON_SALE', 4, 91),
('TPE Yoga Mat',                        'OTHER',       'Non-slip, eco-friendly, used 2 months',            'GOOD',     35.00,  '["https://placehold.co/300x200/EEE/555?text=YogaMat"]',      'ON_SALE', 5, 27),
('Stainless Steel Electric Kettle 1.5L','LIFESTYLE',   'Auto shut-off, like new',                          'LIKE_NEW', 40.00,  '["https://placehold.co/300x200/EEE/555?text=Kettle"]',       'ON_SALE', 5, 62);

-- =============================================
-- 3. Sample Orders (statuses match OrderStatus: PENDING / CONFIRMED / CANCELLED)
-- =============================================
INSERT INTO t_trade_order (buyer_id, seller_id, goods_id, status, created_at, completed_at) VALUES
(2, 1, 1, 'CONFIRMED', '2026-03-10 10:30:00', '2026-03-15 14:00:00'),
(3, 2, 3, 'PENDING',   '2026-03-20 16:00:00', NULL),
(4, 3, 5, 'PENDING',   '2026-03-25 09:15:00', NULL);

-- =============================================
-- 4. Sample Evaluations (ratings match Evaluation: GOOD / NEUTRAL / BAD)
-- =============================================
INSERT INTO t_evaluation (order_id, reviewer_id, reviewee_id, rating, content) VALUES
(1, 2, 1, 'GOOD', 'The textbook is in great condition! Fast delivery.'),
(1, 1, 2, 'GOOD', 'Great buyer, smooth transaction.');

-- =============================================
-- 5. Sample Notifications
-- =============================================
INSERT INTO t_notification (receiver_id, content, is_read, event_type, related_id) VALUES
(1, 'Your goods "Calculus Textbook 7th Edition" has been sold.', 1, 'ORDER', 1),
(2, 'Your order for "Mechanical Keyboard - Cherry MX" is pending.', 0, 'ORDER', 3);
