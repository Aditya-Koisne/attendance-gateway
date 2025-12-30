-- ============================================
-- ATTENDANCE GATEWAY - COMPLETE DATABASE SCHEMA
-- PostgreSQL DDL Script
-- ============================================

-- Drop existing tables if needed (use with caution!)
-- DROP TABLE IF EXISTS punches CASCADE;
-- DROP TABLE IF EXISTS device_status CASCADE;
-- DROP TABLE IF EXISTS devices CASCADE;
-- DROP TABLE IF EXISTS users CASCADE;
-- DROP TABLE IF EXISTS authorities CASCADE;

-- ============================================
-- 1. USERS TABLE - User Management
-- ============================================
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- 2. AUTHORITIES TABLE - Role Management
-- ============================================
CREATE TABLE IF NOT EXISTS authorities (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL,
    authority VARCHAR(255) NOT NULL,
    UNIQUE(username, authority),
    FOREIGN KEY (username) REFERENCES users(username) ON DELETE CASCADE
);

-- ============================================
-- 3. DEVICES TABLE - Device Registry
-- ============================================
CREATE TABLE IF NOT EXISTS devices (
    -- ✅ REMOVED: id BIGSERIAL (not needed - device_sn is PRIMARY KEY)
    device_sn VARCHAR(255) PRIMARY KEY,  -- ✅ CHANGED: Now PRIMARY KEY
    device_name VARCHAR(255) NOT NULL,
    device_model VARCHAR(255),
    device_type VARCHAR(50) NOT NULL DEFAULT 'BIOMETRIC',
    manufacturer VARCHAR(255),
    mac_address VARCHAR(255) UNIQUE,
    sentry_gateway_mac VARCHAR(255),
    location VARCHAR(255),
    ip_address VARCHAR(15),
    port INTEGER DEFAULT 8000,
    username VARCHAR(255),
    password VARCHAR(255),
    enabled BOOLEAN NOT NULL DEFAULT true,
    last_sync TIMESTAMP,
    status VARCHAR(50) DEFAULT 'OFFLINE',
    online BOOLEAN DEFAULT false,
    is_online BOOLEAN DEFAULT false,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- 4. DEVICE_STATUS TABLE - Device Real-time Status
-- ============================================
CREATE TABLE IF NOT EXISTS device_status (
    device_sn VARCHAR(255) PRIMARY KEY,  -- ✅ CHANGED: Now PRIMARY KEY
    device_name VARCHAR(255),
    status VARCHAR(50) NOT NULL DEFAULT 'OFFLINE',
    online BOOLEAN DEFAULT false,
    online_status VARCHAR(50) DEFAULT 'OFFLINE',
    last_heartbeat TIMESTAMP,
    last_sync TIMESTAMP,
    sync_count INTEGER DEFAULT 0,
    error_count INTEGER DEFAULT 0,
    last_error TEXT,
    cpu_usage NUMERIC(5,2),
    memory_usage NUMERIC(5,2),
    disk_usage NUMERIC(5,2),
    network_status VARCHAR(50),
    punch_count INTEGER DEFAULT 0,
    pending_punches INTEGER DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (device_sn) REFERENCES devices(device_sn) ON DELETE CASCADE  -- ✅ CORRECT FK
);

-- ============================================
-- 5. PUNCHES TABLE - Attendance Records
-- ============================================
CREATE TABLE IF NOT EXISTS punches (
    id BIGSERIAL PRIMARY KEY,

    -- Device Information
    device_sn VARCHAR(255) NOT NULL,
    device_name VARCHAR(255),
    device_mac_address VARCHAR(255),
    sentry_gateway_mac VARCHAR(255),

    -- Employee Information
    emp_code VARCHAR(255),
    emp_id VARCHAR(255),
    cid VARCHAR(255),

    -- Punch Information
    punch_time TIMESTAMP,
    ts TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    real_date VARCHAR(50),
    real_time VARCHAR(50),

    -- Biometric Details
    verify_mode VARCHAR(100),
    verify_method VARCHAR(100),
    user_id VARCHAR(255),
    bio_type VARCHAR(50),

    -- Direction Status
    in_out_status VARCHAR(50),
    inout_status VARCHAR(50),
    direction VARCHAR(20),

    -- Processing Status
    status VARCHAR(50) NOT NULL DEFAULT 'PENDING',

    -- Sentry/API Status
    sent_status VARCHAR(50),
    sent_at TIMESTAMP,
    sent_response TEXT,

    -- Raw Data
    raw_data TEXT,
    raw_json JSONB,

    -- Retry Information
    retry_count INTEGER DEFAULT 0,
    max_retries INTEGER DEFAULT 3,
    next_attempt_at TIMESTAMP,

    -- Error Tracking
    last_error TEXT,
    error_type VARCHAR(100),
    error_message TEXT,

    -- Additional Fields
    source VARCHAR(100) DEFAULT 'DEVICE',
    sync_id VARCHAR(255),
    gateway_id VARCHAR(255),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- ============================================
-- 6. INDEXES FOR PERFORMANCE
-- ============================================

-- Punches indexes
CREATE INDEX IF NOT EXISTS idx_punches_device_sn ON punches(device_sn);
CREATE INDEX IF NOT EXISTS idx_punches_emp_code ON punches(emp_code);
CREATE INDEX IF NOT EXISTS idx_punches_emp_id ON punches(emp_id);
CREATE INDEX IF NOT EXISTS idx_punches_status ON punches(status);
CREATE INDEX IF NOT EXISTS idx_punches_ts ON punches(ts DESC);
CREATE INDEX IF NOT EXISTS idx_punches_created_at ON punches(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_punches_device_status ON punches(device_sn, status);
CREATE INDEX IF NOT EXISTS idx_punches_sent_at ON punches(sent_at DESC);
CREATE INDEX IF NOT EXISTS idx_punches_cid ON punches(cid);

-- Device indexes
CREATE INDEX IF NOT EXISTS idx_devices_device_sn ON devices(device_sn);
CREATE INDEX IF NOT EXISTS idx_devices_mac_address ON devices(mac_address);
CREATE INDEX IF NOT EXISTS idx_devices_enabled ON devices(enabled);
CREATE INDEX IF NOT EXISTS idx_devices_status ON devices(status);

-- Device status indexes
CREATE INDEX IF NOT EXISTS idx_device_status_device_sn ON device_status(device_sn);
CREATE INDEX IF NOT EXISTS idx_device_status_online ON device_status(online);
CREATE INDEX IF NOT EXISTS idx_device_status_last_sync ON device_status(last_sync);

-- User indexes
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_authorities_username ON authorities(username);

-- ============================================
-- 7. VIEW - Pending Punches
-- ============================================
CREATE OR REPLACE VIEW pending_punches_view AS
SELECT
    p.id,
    p.device_sn,
    p.emp_code,
    p.emp_id,
    p.cid,
    p.ts,
    p.real_date,
    p.real_time,
    p.inout_status,
    p.status,
    p.retry_count,
    p.created_at
FROM punches p
WHERE p.status = 'PENDING'
ORDER BY p.created_at ASC;

-- ============================================
-- 8. VIEW - Failed Punches
-- ============================================
CREATE OR REPLACE VIEW failed_punches_view AS
SELECT
    p.id,
    p.device_sn,
    p.emp_code,
    p.emp_id,
    p.cid,
    p.ts,
    p.status,
    p.last_error,
    p.retry_count,
    p.next_attempt_at,
    p.created_at
FROM punches p
WHERE p.status = 'DEAD' OR (p.status = 'PENDING' AND p.retry_count >= p.max_retries)
ORDER BY p.created_at DESC;

-- ============================================
-- 9. VIEW - Queue Health
-- ============================================
CREATE OR REPLACE VIEW queue_health_view AS
SELECT
    COUNT(CASE WHEN status = 'PENDING' THEN 1 END) as pending_count,
    COUNT(CASE WHEN status = 'SENT' THEN 1 END) as sent_count,
    COUNT(CASE WHEN status = 'DEAD' THEN 1 END) as error_count,
    COUNT(*) as total_count,
    ROUND(COUNT(CASE WHEN status = 'SENT' THEN 1 END) * 100.0 / NULLIF(COUNT(*), 0), 2) as success_rate
FROM punches
WHERE created_at >= CURRENT_TIMESTAMP - INTERVAL '24 hours';

-- ============================================
-- 10. VIEW - Device Health
-- ============================================
CREATE OR REPLACE VIEW device_health_view AS
SELECT
    ds.device_sn,
    d.device_name,
    ds.status,
    ds.online,
    ds.last_heartbeat,
    ds.last_sync,
    ds.sync_count,
    ds.error_count,
    COUNT(p.id) as punch_count_today,
    COUNT(CASE WHEN p.status = 'PENDING' THEN 1 END) as pending_count,
    CASE
        WHEN ds.online = true AND ds.last_sync > CURRENT_TIMESTAMP - INTERVAL '5 minutes' THEN 'HEALTHY'
        WHEN ds.online = true AND ds.last_sync > CURRENT_TIMESTAMP - INTERVAL '1 hour' THEN 'DEGRADED'
        ELSE 'OFFLINE'
    END as health_status
FROM device_status ds
LEFT JOIN devices d ON ds.device_sn = d.device_sn
LEFT JOIN punches p ON ds.device_sn = p.device_sn AND p.created_at >= CURRENT_TIMESTAMP - INTERVAL '24 hours'
GROUP BY ds.device_sn, d.device_name, ds.status, ds.online, ds.last_heartbeat, ds.last_sync, ds.sync_count, ds.error_count;

-- ============================================
-- 11. SAMPLE DATA - For Testing
-- ============================================

-- Insert test user
INSERT INTO users (username, password, enabled)
VALUES ('admin', 'admin123', true)
ON CONFLICT (username) DO NOTHING;

-- Insert admin authority
INSERT INTO authorities (username, authority)
VALUES ('admin', 'ROLE_ADMIN')
ON CONFLICT (username, authority) DO NOTHING;

-- ============================================
-- 12. TEST DEVICE - Example
-- ============================================
INSERT INTO devices (
    device_sn,
    device_name,
    device_type,
    manufacturer,
    mac_address,
    sentry_gateway_mac,
    status,
    online,
    enabled
)
VALUES (
    'IDENTIX-431',
    'Identix Device - Building A',
    'BIOMETRIC',
    'Identix',
    '00-17-61-12-a4-c5',
    '06-EA-56-69-D6-D8',
    'ONLINE',
    true,
    true
)
ON CONFLICT (device_sn) DO UPDATE SET
    device_name = EXCLUDED.device_name,
    mac_address = EXCLUDED.mac_address,
    sentry_gateway_mac = EXCLUDED.sentry_gateway_mac;

-- Insert device status
INSERT INTO device_status (
    device_sn,
    device_name,
    status,
    online,
    online_status
)
VALUES (
    'IDENTIX-431',
    'Identix Device - Building A',
    'ONLINE',
    true,
    'ONLINE'
)
ON CONFLICT (device_sn) DO UPDATE SET
    status = EXCLUDED.status,
    online = EXCLUDED.online;

-- ============================================
-- END OF SCHEMA
-- ============================================
