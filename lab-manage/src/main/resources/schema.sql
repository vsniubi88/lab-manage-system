-- Schema for H2 database - lab_management
-- Table creation order is important due to foreign key constraints
-- Uses CREATE TABLE IF NOT EXISTS to be safe for repeated runs

-- 1. User table (base table)
CREATE TABLE IF NOT EXISTS "user" (
    "user_id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "username" VARCHAR(50) NOT NULL,
    "password" VARCHAR(100) NOT NULL,
    "real_name" VARCHAR(20) NOT NULL,
    "role" VARCHAR(10) NOT NULL,
    "phone" VARCHAR(11),
    "email" VARCHAR(50),
    "student_no" VARCHAR(20),
    "class_name" VARCHAR(50),
    "status" INTEGER DEFAULT 1,
    "create_time" TIMESTAMP
);

-- 2. DeviceType table (base table)
CREATE TABLE IF NOT EXISTS "device_type" (
    "type_id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "type_name" VARCHAR(30) NOT NULL
);

-- 3. Lab table (depends on User for lab_manager)
CREATE TABLE IF NOT EXISTS "lab" (
    "lab_id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "lab_name" VARCHAR(50) NOT NULL,
    "location" VARCHAR(100),
    "description" TEXT,
    "open_time" VARCHAR(100),
    "status" INTEGER DEFAULT 1
);

-- 4. lab_manager table (depends on Lab and User)
CREATE TABLE IF NOT EXISTS "lab_manager" (
    "lab_id" BIGINT NOT NULL,
    "user_id" BIGINT NOT NULL,
    PRIMARY KEY ("lab_id", "user_id")
);

-- 5. lab_supervisor table (depends on Lab and User)
CREATE TABLE IF NOT EXISTS "lab_supervisor" (
    "lab_id" BIGINT NOT NULL,
    "user_id" BIGINT NOT NULL,
    PRIMARY KEY ("lab_id", "user_id")
);

-- 6. Device table (depends on DeviceType, Lab, User)
CREATE TABLE IF NOT EXISTS "device" (
    "device_id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "device_code" VARCHAR(50) UNIQUE,
    "device_name" VARCHAR(100) NOT NULL,
    "model" VARCHAR(50),
    "type_id" BIGINT,
    "lab_id" BIGINT,
    "manager_id" BIGINT,
    "status" VARCHAR(20) NOT NULL,
    "price" DECIMAL(10,2),
    "purchase_date" DATE,
    "enable_date" DATE,
    "remark" TEXT,
    "image_url" VARCHAR(255),
    "device_type" VARCHAR(30),
    "stock" INTEGER DEFAULT 0,
    "create_time" TIMESTAMP,
    "update_time" TIMESTAMP,
    "create_by" BIGINT,
    "update_by" BIGINT,
    "deleted" BOOLEAN DEFAULT FALSE
);

-- 7. Apply table (depends on User, Device)
CREATE TABLE IF NOT EXISTS "apply" (
    "apply_id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "user_id" BIGINT,
    "device_id" BIGINT,
    "purpose" VARCHAR(255) NOT NULL,
    "start_time" TIMESTAMP NOT NULL,
    "end_time" TIMESTAMP NOT NULL,
    "status" VARCHAR(20) NOT NULL,
    "approve_user_id" BIGINT,
    "first_approve_user_id" BIGINT,
    "second_approve_user_id" BIGINT,
    "remark" VARCHAR(255),
    "first_approve_remark" VARCHAR(255),
    "second_approve_remark" VARCHAR(255),
    "create_time" TIMESTAMP,
    "update_time" TIMESTAMP,
    "approve_time" TIMESTAMP,
    "first_approve_time" TIMESTAMP,
    "second_approve_time" TIMESTAMP,
    "approve_level" VARCHAR(20) DEFAULT 'ONE',
    "need_return" BOOLEAN DEFAULT TRUE,
    "create_by" BIGINT,
    "update_by" BIGINT,
    "deleted" BOOLEAN DEFAULT FALSE
);

-- 8. Repair table (depends on User, Device)
CREATE TABLE IF NOT EXISTS "repair" (
    "repair_id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "device_id" BIGINT,
    "user_id" BIGINT,
    "description" TEXT NOT NULL,
    "status" VARCHAR(20),
    "handle_user_id" BIGINT,
    "create_time" TIMESTAMP,
    "update_time" TIMESTAMP,
    "finish_time" TIMESTAMP,
    "create_by" BIGINT,
    "update_by" BIGINT,
    "deleted" BOOLEAN DEFAULT FALSE
);

-- 9. BorrowRecord table (depends on Apply, Device, User)
CREATE TABLE IF NOT EXISTS "borrow_record" (
    "record_id" BIGINT AUTO_INCREMENT PRIMARY KEY,
    "apply_id" BIGINT,
    "device_id" BIGINT,
    "user_id" BIGINT,
    "borrow_time" TIMESTAMP,
    "return_time" TIMESTAMP,
    "status" VARCHAR(20),
    "create_time" TIMESTAMP,
    "update_time" TIMESTAMP,
    "create_by" BIGINT,
    "update_by" BIGINT,
    "deleted" BOOLEAN DEFAULT FALSE
);

-- 10. Add foreign key constraints after all tables are created
ALTER TABLE "lab_manager" ADD CONSTRAINT "FK_lab_manager_lab" FOREIGN KEY ("lab_id") REFERENCES "lab"("lab_id") ON DELETE CASCADE;
ALTER TABLE "lab_manager" ADD CONSTRAINT "FK_lab_manager_user" FOREIGN KEY ("user_id") REFERENCES "user"("user_id") ON DELETE CASCADE;

ALTER TABLE "lab_supervisor" ADD CONSTRAINT "FK_lab_supervisor_lab" FOREIGN KEY ("lab_id") REFERENCES "lab"("lab_id") ON DELETE CASCADE;
ALTER TABLE "lab_supervisor" ADD CONSTRAINT "FK_lab_supervisor_user" FOREIGN KEY ("user_id") REFERENCES "user"("user_id") ON DELETE CASCADE;

ALTER TABLE "device" ADD CONSTRAINT "FK_device_type" FOREIGN KEY ("type_id") REFERENCES "device_type"("type_id");
ALTER TABLE "device" ADD CONSTRAINT "FK_device_lab" FOREIGN KEY ("lab_id") REFERENCES "lab"("lab_id");
ALTER TABLE "device" ADD CONSTRAINT "FK_device_manager" FOREIGN KEY ("manager_id") REFERENCES "user"("user_id");

ALTER TABLE "apply" ADD CONSTRAINT "FK_apply_user" FOREIGN KEY ("user_id") REFERENCES "user"("user_id");
ALTER TABLE "apply" ADD CONSTRAINT "FK_apply_device" FOREIGN KEY ("device_id") REFERENCES "device"("device_id");
ALTER TABLE "apply" ADD CONSTRAINT "FK_apply_approve_user" FOREIGN KEY ("approve_user_id") REFERENCES "user"("user_id");
ALTER TABLE "apply" ADD CONSTRAINT "FK_apply_first_approve_user" FOREIGN KEY ("first_approve_user_id") REFERENCES "user"("user_id");
ALTER TABLE "apply" ADD CONSTRAINT "FK_apply_second_approve_user" FOREIGN KEY ("second_approve_user_id") REFERENCES "user"("user_id");

ALTER TABLE "repair" ADD CONSTRAINT "FK_repair_device" FOREIGN KEY ("device_id") REFERENCES "device"("device_id");
ALTER TABLE "repair" ADD CONSTRAINT "FK_repair_user" FOREIGN KEY ("user_id") REFERENCES "user"("user_id");
ALTER TABLE "repair" ADD CONSTRAINT "FK_repair_handle_user" FOREIGN KEY ("handle_user_id") REFERENCES "user"("user_id");

ALTER TABLE "borrow_record" ADD CONSTRAINT "FK_borrow_apply" FOREIGN KEY ("apply_id") REFERENCES "apply"("apply_id");
ALTER TABLE "borrow_record" ADD CONSTRAINT "FK_borrow_device" FOREIGN KEY ("device_id") REFERENCES "device"("device_id");
ALTER TABLE "borrow_record" ADD CONSTRAINT "FK_borrow_user" FOREIGN KEY ("user_id") REFERENCES "user"("user_id");

-- 11. Create indexes
CREATE INDEX IF NOT EXISTS "idx_device_code" ON "device"("device_code");
CREATE INDEX IF NOT EXISTS "idx_device_lab_id" ON "device"("lab_id");
CREATE INDEX IF NOT EXISTS "idx_device_status" ON "device"("status");
CREATE INDEX IF NOT EXISTS "idx_device_type_category" ON "device"("device_type");
CREATE INDEX IF NOT EXISTS "idx_device_manager_id" ON "device"("manager_id");
CREATE INDEX IF NOT EXISTS "idx_device_deleted" ON "device"("deleted");

CREATE INDEX IF NOT EXISTS "idx_apply_user_id" ON "apply"("user_id");
CREATE INDEX IF NOT EXISTS "idx_apply_device_id" ON "apply"("device_id");
CREATE INDEX IF NOT EXISTS "idx_apply_status" ON "apply"("status");
CREATE INDEX IF NOT EXISTS "idx_apply_create_time" ON "apply"("create_time");
CREATE INDEX IF NOT EXISTS "idx_apply_deleted" ON "apply"("deleted");

CREATE INDEX IF NOT EXISTS "idx_repair_device_id" ON "repair"("device_id");
CREATE INDEX IF NOT EXISTS "idx_repair_user_id" ON "repair"("user_id");
CREATE INDEX IF NOT EXISTS "idx_repair_status" ON "repair"("status");
CREATE INDEX IF NOT EXISTS "idx_repair_create_time" ON "repair"("create_time");
CREATE INDEX IF NOT EXISTS "idx_repair_deleted" ON "repair"("deleted");

CREATE INDEX IF NOT EXISTS "idx_borrow_apply_id" ON "borrow_record"("apply_id");
CREATE INDEX IF NOT EXISTS "idx_borrow_device_id" ON "borrow_record"("device_id");
CREATE INDEX IF NOT EXISTS "idx_borrow_user_id" ON "borrow_record"("user_id");
CREATE INDEX IF NOT EXISTS "idx_borrow_status" ON "borrow_record"("status");
CREATE INDEX IF NOT EXISTS "idx_borrow_borrow_time" ON "borrow_record"("borrow_time");
CREATE INDEX IF NOT EXISTS "idx_borrow_deleted" ON "borrow_record"("deleted");
