-- Sample data for Spring Boot Microservice Template
-- Use this for development and testing

-- Insert sample categories
INSERT INTO sample_categories (category_name, description, start_date, end_date) VALUES
('Technology', 'Technology and software related items', '2025-01-01', '2025-12-31'),
('Business', 'Business operations and services', '2025-01-01', '2025-12-31'),
('Personal', 'Personal use items and services', '2025-01-01', '2025-12-31'),
('Education', 'Learning and development', '2025-01-01', '2025-12-31');

-- Insert sample entities
INSERT INTO samples (name, description, value, category, type, created_date, status, created_time, row_hash) VALUES
('Sample Item 1', 'First sample item for testing', 99.99, 'Technology', 'Product', '2025-10-18', 'Active', NOW(), 'hash1'),
('Sample Item 2', 'Second sample item for testing', 149.50, 'Business', 'Service', '2025-10-18', 'Active', NOW(), 'hash2'),
('Sample Item 3', 'Third sample item for testing', 75.25, 'Personal', 'Product', '2025-10-17', 'Pending', NOW(), 'hash3'),
('Sample Item 4', 'Fourth sample item for testing', 200.00, 'Education', 'Course', '2025-10-16', 'Completed', NOW(), 'hash4');

-- Insert sample projections
INSERT INTO sample_projections (name, description, value, category, type, projected_date, status, created_time, row_hash) VALUES
('Projected Item 1', 'First projected item', 120.00, 'Technology', 'Product', '2025-11-01', 'Planned', NOW(), 'proj_hash1'),
('Projected Item 2', 'Second projected item', 85.75, 'Business', 'Service', '2025-11-15', 'Planned', NOW(), 'proj_hash2'),
('Projected Item 3', 'Third projected item', 300.00, 'Education', 'Course', '2025-12-01', 'Researching', NOW(), 'proj_hash3');

-- Insert cache entries
INSERT INTO local_cache (cache_key, cache_value) VALUES
('app_version', '1.0.0'),
('last_backup', '2025-10-18T19:36:09Z'),
('feature_flags', '{"enable_audit": true, "enable_backup": true}'),
('user_preferences', '{"theme": "dark", "language": "en"}');

-- Insert summary data
INSERT INTO sample_summary (category, type, user_name, total_value) VALUES
('Technology', 'Product', 'admin', 219.99),
('Business', 'Service', 'admin', 235.25),
('Education', 'Course', 'admin', 500.00),
('Personal', 'Product', 'admin', 75.25);

-- Insert category analysis data
INSERT INTO sample_category_analysis (category, type, status, subcategory, total_value, record_count) VALUES
('Technology', 'Product', 'Active', 'Hardware', 99.99, 1),
('Business', 'Service', 'Active', 'Consulting', 149.50, 1),
('Personal', 'Product', 'Pending', 'Lifestyle', 75.25, 1),
('Education', 'Course', 'Completed', 'Online', 200.00, 1);

-- Insert app configuration
INSERT INTO app_config (config_key, config_value, description) VALUES
('max_file_size', '10485760', 'Maximum file upload size in bytes (10MB)'),
('backup_retention_days', '30', 'Number of days to retain backup files'),
('enable_logging', 'true', 'Enable detailed application logging'),
('api_rate_limit', '100', 'API requests per minute limit'),
('default_category', 'General', 'Default category for new items');