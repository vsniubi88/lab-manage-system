-- Database Migration Script
-- Date: 2026-04-03
-- Purpose: Add review fields for two-level approval process

-- Add first_approve_user_id column to apply table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'apply' 
                   AND column_name = 'first_approve_user_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE apply ADD COLUMN first_approve_user_id BIGINT COMMENT "first level approve user id"', 'SELECT "Column first_approve_user_id already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add second_approve_user_id column to apply table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'apply' 
                   AND column_name = 'second_approve_user_id');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE apply ADD COLUMN second_approve_user_id BIGINT COMMENT "second level approve user id"', 'SELECT "Column second_approve_user_id already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add first_approve_remark column to apply table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'apply' 
                   AND column_name = 'first_approve_remark');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE apply ADD COLUMN first_approve_remark VARCHAR(255) COMMENT "first level approve remark"', 'SELECT "Column first_approve_remark already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add second_approve_remark column to apply table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'apply' 
                   AND column_name = 'second_approve_remark');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE apply ADD COLUMN second_approve_remark VARCHAR(255) COMMENT "second level approve remark"', 'SELECT "Column second_approve_remark already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add first_approve_time column to apply table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'apply' 
                   AND column_name = 'first_approve_time');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE apply ADD COLUMN first_approve_time DATETIME COMMENT "first level approve time"', 'SELECT "Column first_approve_time already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add second_approve_time column to apply table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'apply' 
                   AND column_name = 'second_approve_time');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE apply ADD COLUMN second_approve_time DATETIME COMMENT "second level approve time"', 'SELECT "Column second_approve_time already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;
