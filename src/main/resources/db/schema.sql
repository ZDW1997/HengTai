-- 用户表 (status: 0-禁用 1-启用)
CREATE TABLE IF NOT EXISTS user (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    nickname VARCHAR(100),
    status INTEGER DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_user_username ON user(username);

-- 插入默认管理员用户 (密码: 123456，使用BCrypt加密)
-- 加密后的密码是 $2a$10$asoehvhFt/M9NnGfGR6ZFuErLK.QZCN7B08VWvVh9OVFYlQ9vygkS
INSERT OR IGNORE INTO user (id, username, password, nickname, status) 
VALUES (1, 'admin', '$2a$10$asoehvhFt/M9NnGfGR6ZFuErLK.QZCN7B08VWvVh9OVFYlQ9vygkS', '管理员', 1);

-- 删除旧表（如果需要重建）
-- DROP TABLE IF EXISTS data_point;
-- DROP TABLE IF EXISTS register_group;
-- DROP TABLE IF EXISTS device;

-- 设备表
CREATE TABLE IF NOT EXISTS device (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    uuid VARCHAR(36) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    protocol VARCHAR(20) DEFAULT 'modbus_tcp',
    host VARCHAR(50),
    port INTEGER DEFAULT 502,
    slave_id INTEGER DEFAULT 1,
    status INTEGER DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 寄存器组表
CREATE TABLE IF NOT EXISTS register_group (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    uuid VARCHAR(36) NOT NULL UNIQUE,
    device_uuid VARCHAR(36) NOT NULL,
    mb_reg_idx INTEGER NOT NULL,
    mb_reg_num INTEGER NOT NULL,
    mb_reg_type VARCHAR(20) DEFAULT 'HOLDING_REGISTER',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (device_uuid) REFERENCES device(uuid) ON DELETE CASCADE
);

-- 数据点表
CREATE TABLE IF NOT EXISTS data_point (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    uuid VARCHAR(36) NOT NULL UNIQUE,
    register_group_uuid VARCHAR(36) NOT NULL,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(20) DEFAULT 'int16',
    reg_idx INTEGER NOT NULL,
    bit_start INTEGER DEFAULT 0,
    bit_length INTEGER DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (register_group_uuid) REFERENCES register_group(uuid) ON DELETE CASCADE
);

-- 创建设备相关索引
CREATE INDEX IF NOT EXISTS idx_device_uuid ON device(uuid);
CREATE INDEX IF NOT EXISTS idx_device_name ON device(name);
CREATE INDEX IF NOT EXISTS idx_register_group_device ON register_group(device_uuid);
CREATE INDEX IF NOT EXISTS idx_data_point_register ON data_point(register_group_uuid);

-- ============================================
-- 规则引擎相关表
-- ============================================

-- 规则表
CREATE TABLE IF NOT EXISTS rule (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    uuid VARCHAR(36) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    status INTEGER DEFAULT 1,
    device_uuid VARCHAR(36),
    version INTEGER DEFAULT 1,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 规则节点表
CREATE TABLE IF NOT EXISTS rule_node (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    uuid VARCHAR(36) NOT NULL UNIQUE,
    rule_uuid VARCHAR(36) NOT NULL,
    node_type VARCHAR(20) NOT NULL,
    node_name VARCHAR(100),
    pos_x INTEGER DEFAULT 0,
    pos_y INTEGER DEFAULT 0,
    config TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 规则边表（节点连接线）
CREATE TABLE IF NOT EXISTS rule_edge (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    uuid VARCHAR(36) NOT NULL UNIQUE,
    rule_uuid VARCHAR(36) NOT NULL,
    source_node_uuid VARCHAR(36) NOT NULL,
    target_node_uuid VARCHAR(36) NOT NULL,
    source_port VARCHAR(10) DEFAULT 'output',
    target_port VARCHAR(10) DEFAULT 'input',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 全局变量表
CREATE TABLE IF NOT EXISTS global_variable (
    uuid VARCHAR(36) PRIMARY KEY,
    variable_name VARCHAR(50) NOT NULL UNIQUE,
    variable_value VARCHAR(500),
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

-- 规则执行日志表
CREATE TABLE IF NOT EXISTS rule_execution_log (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    rule_uuid VARCHAR(36) NOT NULL,
    triggered_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    input_data TEXT,
    output_result TEXT,
    status VARCHAR(20),
    error_msg VARCHAR(500)
);

-- 规则引擎索引
CREATE INDEX IF NOT EXISTS idx_rule_device ON rule(device_uuid);
CREATE INDEX IF NOT EXISTS idx_rule_node_rule ON rule_node(rule_uuid);
CREATE INDEX IF NOT EXISTS idx_edge_rule ON rule_edge(rule_uuid);
CREATE INDEX IF NOT EXISTS idx_log_rule ON rule_execution_log(rule_uuid);
CREATE INDEX IF NOT EXISTS idx_log_triggered ON rule_execution_log(triggered_at);
