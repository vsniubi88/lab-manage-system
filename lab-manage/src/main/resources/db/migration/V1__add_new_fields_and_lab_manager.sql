-- Database Migration Script
-- Date: 2026-03-28
-- Purpose: Support new business requirements including multiple lab managers, device images, user student number and class

-- Add student_no column to user table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'user' 
                   AND column_name = 'student_no');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE user ADD COLUMN student_no VARCHAR(20) COMMENT "student number"', 'SELECT "Column student_no already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add class_name column to user table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'user' 
                   AND column_name = 'class_name');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE user ADD COLUMN class_name VARCHAR(50) COMMENT "class name"', 'SELECT "Column class_name already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add description column to lab table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'lab' 
                   AND column_name = 'description');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE lab ADD COLUMN description TEXT COMMENT "lab description"', 'SELECT "Column description already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add open_time column to lab table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'lab' 
                   AND column_name = 'open_time');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE lab ADD COLUMN open_time VARCHAR(100) COMMENT "opening hours"', 'SELECT "Column open_time already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Add image_url column to device table if not exists
SET @col_exists = (SELECT COUNT(*) FROM information_schema.columns 
                   WHERE table_schema = DATABASE() 
                   AND table_name = 'device' 
                   AND column_name = 'image_url');
SET @sql = IF(@col_exists = 0, 'ALTER TABLE device ADD COLUMN image_url VARCHAR(255) COMMENT "device image URL"', 'SELECT "Column image_url already exists"');
PREPARE stmt FROM @sql;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- Create lab_manager table for many-to-many relationship
CREATE TABLE IF NOT EXISTS lab_manager (
    lab_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    PRIMARY KEY (lab_id, user_id),
    FOREIGN KEY (lab_id) REFERENCES lab(lab_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES user(user_id) ON DELETE CASCADE
) COMMENT='Lab manager association table';

-- Migrate existing manager relationships to lab_manager table
INSERT IGNORE INTO lab_manager (lab_id, user_id)
SELECT lab_id, manager_id 
FROM lab 
WHERE manager_id IS NOT NULL;