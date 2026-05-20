-- Campus Second-hand Trading Platform Database Schema
-- Database: campus_trade
-- Character Set: utf8mb4, Collation: utf8mb4_unicode_ci

CREATE DATABASE IF NOT EXISTS campus_trade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE campus_trade;

-- 1. User Table
CREATE TABLE t_user (
    id          BIGINT AUTO_INCREMENT COMMENT 'Primary Key',
    username    VARCHAR(50)  NOT NULL COMMENT 'Username',
    password    VARCHAR(255) NOT NULL COMMENT 'Encrypted password',
    email       VARCHAR(100) COMMENT 'Email address',
    phone       VARCHAR(20)  COMMENT 'Phone number',
    avatar      VARCHAR(500) COMMENT 'Avatar URL',
    credit_score INT         DEFAULT 100 COMMENT 'Credit score, default 100',
    role        VARCHAR(20)  DEFAULT 'USER' COMMENT 'Role: USER, ADMIN',
    deleted     TINYINT      DEFAULT 0 COMMENT 'Soft delete flag: 0-normal, 1-deleted',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    PRIMARY KEY (id),
    INDEX idx_username (username),
    INDEX idx_role (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='User Table';

-- 2. Goods Table
CREATE TABLE t_goods (
    id          BIGINT AUTO_INCREMENT COMMENT 'Primary Key',
    title       VARCHAR(200) NOT NULL COMMENT 'Goods title',
    category    VARCHAR(30)  NOT NULL COMMENT 'Category',
    description TEXT         COMMENT 'Detailed description',
    `condition` VARCHAR(20)  COMMENT 'Condition: NEW, LIKE_NEW, GOOD, FAIR',
    price       DECIMAL(10,2) NOT NULL COMMENT 'Price',
    images      TEXT         COMMENT 'Image URLs, comma-separated',
    status      VARCHAR(20)  DEFAULT 'PENDING_AUDIT' COMMENT 'Status: PENDING_AUDIT, ON_SALE, SOLD, OFF_SHELF, REJECTED',
    seller_id   BIGINT       NOT NULL COMMENT 'Seller user ID',
    view_count  INT          DEFAULT 0 COMMENT 'View count',
    deleted     TINYINT      DEFAULT 0 COMMENT 'Soft delete flag: 0-normal, 1-deleted',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    updated_at  DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT 'Update time',
    PRIMARY KEY (id),
    INDEX idx_category (category),
    INDEX idx_status (status),
    INDEX idx_seller_id (seller_id),
    INDEX idx_created_at (created_at),
    FULLTEXT INDEX ft_title_description (title, description)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Goods Table';

-- 3. Trade Order Table
CREATE TABLE t_trade_order (
    id           BIGINT AUTO_INCREMENT COMMENT 'Primary Key',
    buyer_id     BIGINT   NOT NULL COMMENT 'Buyer user ID',
    seller_id    BIGINT   NOT NULL COMMENT 'Seller user ID',
    goods_id     BIGINT   NOT NULL COMMENT 'Goods ID',
    status       VARCHAR(20) DEFAULT 'PENDING' COMMENT 'Order status: PENDING, PAID, SHIPPED, COMPLETED, CANCELLED, REFUNDING',
    deleted      TINYINT  DEFAULT 0 COMMENT 'Soft delete flag: 0-normal, 1-deleted',
    created_at   DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    completed_at DATETIME COMMENT 'Completion time',
    PRIMARY KEY (id),
    INDEX idx_buyer_id (buyer_id),
    INDEX idx_seller_id (seller_id),
    INDEX idx_goods_id (goods_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Trade Order Table';

-- 4. Evaluation Table
CREATE TABLE t_evaluation (
    id          BIGINT AUTO_INCREMENT COMMENT 'Primary Key',
    order_id    BIGINT   NOT NULL COMMENT 'Associated order ID',
    reviewer_id BIGINT   NOT NULL COMMENT 'Reviewer user ID',
    reviewee_id BIGINT   NOT NULL COMMENT 'Reviewee user ID',
    rating      VARCHAR(10) NOT NULL COMMENT 'Rating: POSITIVE, NEUTRAL, NEGATIVE',
    content     VARCHAR(500) COMMENT 'Evaluation content',
    deleted     TINYINT  DEFAULT 0 COMMENT 'Soft delete flag: 0-normal, 1-deleted',
    created_at  DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (id),
    INDEX idx_order_id (order_id),
    INDEX idx_reviewer_id (reviewer_id),
    INDEX idx_reviewee_id (reviewee_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Evaluation Table';

-- 5. Report Table
CREATE TABLE t_report (
    id          BIGINT AUTO_INCREMENT COMMENT 'Primary Key',
    reporter_id BIGINT       NOT NULL COMMENT 'Reporter user ID',
    goods_id    BIGINT       NOT NULL COMMENT 'Reported goods ID',
    type        VARCHAR(20)  NOT NULL COMMENT 'Report type: FRAUD, FAKE, SPAM, OTHER',
    description VARCHAR(500) COMMENT 'Report description',
    status      VARCHAR(20)  DEFAULT 'PENDING' COMMENT 'Report status: PENDING, PROCESSING, RESOLVED, DISMISSED',
    result      VARCHAR(500) COMMENT 'Processing result',
    deleted     TINYINT      DEFAULT 0 COMMENT 'Soft delete flag: 0-normal, 1-deleted',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (id),
    INDEX idx_reporter_id (reporter_id),
    INDEX idx_goods_id (goods_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Report Table';

-- 6. Notification Table
CREATE TABLE t_notification (
    id          BIGINT AUTO_INCREMENT COMMENT 'Primary Key',
    receiver_id BIGINT       NOT NULL COMMENT 'Receiver user ID',
    content     VARCHAR(500) NOT NULL COMMENT 'Notification content',
    is_read     TINYINT      DEFAULT 0 COMMENT 'Read flag: 0-unread, 1-read',
    event_type  VARCHAR(30)  COMMENT 'Event type: ORDER, REPORT, SYSTEM',
    related_id  BIGINT       COMMENT 'Related business ID',
    deleted     TINYINT      DEFAULT 0 COMMENT 'Soft delete flag: 0-normal, 1-deleted',
    created_at  DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT 'Creation time',
    PRIMARY KEY (id),
    INDEX idx_receiver_id (receiver_id),
    INDEX idx_is_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='Notification Table';
