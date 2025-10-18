-- MySQL 8 Schema for Spring Boot Microservice Template
-- Based on statement-based budgeting microservice patterns
-- All VARCHAR columns (no ENUM), proper indexing, deduplication support

-- Main entity table (equivalent to budget_transactions)
CREATE TABLE samples (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    value DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    category VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL,
    created_date DATE NOT NULL,
    status VARCHAR(64),
    created_time DATETIME,
    row_hash VARCHAR(64),
    INDEX idx_category (category),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_created_date (created_date),
    UNIQUE INDEX uniq_sample_hash (row_hash, category)
);

-- Secondary entity table for projections/forecasting
CREATE TABLE sample_projections (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    description VARCHAR(500),
    value DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    category VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL,
    projected_date DATE,
    status VARCHAR(64),
    created_time DATETIME,
    row_hash VARCHAR(64),
    INDEX idx_category (category),
    INDEX idx_type (type),
    INDEX idx_status (status),
    INDEX idx_projected_date (projected_date),
    UNIQUE INDEX uniq_projection_hash (row_hash, category)
);

-- Categories/periods management table
CREATE TABLE sample_categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_name VARCHAR(128) NOT NULL UNIQUE,
    description VARCHAR(500),
    start_date DATE,
    end_date DATE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category_name (category_name),
    INDEX idx_date_range (start_date, end_date)
);

-- Key-value cache table for application metadata
CREATE TABLE local_cache (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    cache_key VARCHAR(128) NOT NULL UNIQUE,
    cache_value TEXT,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_cache_key (cache_key)
);

-- Summary/reporting table
CREATE TABLE sample_summary (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL,
    user_name VARCHAR(64) NOT NULL,
    total_value DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_category (category),
    INDEX idx_type (type),
    INDEX idx_user (user_name),
    UNIQUE KEY uniq_summary (category, type, user_name)
);

-- Category breakdown/analysis table
CREATE TABLE sample_category_analysis (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category VARCHAR(128) NOT NULL,
    type VARCHAR(32) NOT NULL,
    status VARCHAR(64) NOT NULL,
    subcategory VARCHAR(128),
    total_value DECIMAL(12,2) NOT NULL DEFAULT 0.00,
    record_count INT NOT NULL DEFAULT 0,
    INDEX idx_category_type (category, type),
    INDEX idx_status (status),
    INDEX idx_subcategory (subcategory)
);

-- Backup/versioning table for workspace state
CREATE TABLE workspace_backups (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    backup_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    workspace_json LONGTEXT NOT NULL,
    samples_hash VARCHAR(64),
    projections_hash VARCHAR(64),
    cache_hash VARCHAR(64),
    version VARCHAR(16),
    description VARCHAR(500),
    INDEX idx_backup_time (backup_time),
    INDEX idx_version (version)
);

-- Audit log table for tracking changes
CREATE TABLE audit_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    table_name VARCHAR(64) NOT NULL,
    record_id BIGINT NOT NULL,
    action VARCHAR(16) NOT NULL, -- INSERT, UPDATE, DELETE
    old_values JSON,
    new_values JSON,
    user_name VARCHAR(64),
    transaction_id VARCHAR(64),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    INDEX idx_table_record (table_name, record_id),
    INDEX idx_action (action),
    INDEX idx_transaction_id (transaction_id),
    INDEX idx_created_at (created_at)
);

-- Configuration table for application settings
CREATE TABLE app_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(128) NOT NULL UNIQUE,
    config_value TEXT,
    description VARCHAR(500),
    is_encrypted BOOLEAN DEFAULT FALSE,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    INDEX idx_config_key (config_key)
);