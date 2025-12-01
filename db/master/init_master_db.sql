-- =============================================
-- 财务SaaS系统数据库初始化脚本
-- 主数据库: finance_master
-- =============================================

-- 创建主数据库
CREATE DATABASE IF NOT EXISTS finance_master CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE finance_master;

-- 租户信息表
CREATE TABLE IF NOT EXISTS tenant_info (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    tenant_id VARCHAR(32) NOT NULL UNIQUE COMMENT '租户ID',
    tenant_name VARCHAR(100) NOT NULL COMMENT '租户名称(分公司名称)',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态: ACTIVE/INACTIVE',
    parent_tenant_id VARCHAR(32) COMMENT '上级租户ID(总部为NULL)',
    contact_person VARCHAR(50) COMMENT '联系人',
    contact_phone VARCHAR(20) COMMENT '联系电话',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '删除标记',
    INDEX idx_tenant_id (tenant_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户信息表';

-- 租户数据源配置表
CREATE TABLE IF NOT EXISTS tenant_datasource (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    tenant_id VARCHAR(32) NOT NULL UNIQUE COMMENT '租户ID',
    db_name VARCHAR(100) NOT NULL COMMENT '数据库名称',
    jdbc_url VARCHAR(500) NOT NULL COMMENT 'JDBC连接URL',
    username VARCHAR(100) NOT NULL COMMENT '数据库用户名',
    password VARCHAR(200) NOT NULL COMMENT '数据库密码(加密)',
    driver_class_name VARCHAR(100) NOT NULL DEFAULT 'com.mysql.cj.jdbc.Driver' COMMENT '驱动类名',
    max_pool_size INT NOT NULL DEFAULT 20 COMMENT '最大连接池大小',
    min_idle INT NOT NULL DEFAULT 5 COMMENT '最小空闲连接数',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE' COMMENT '状态',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    INDEX idx_tenant_id (tenant_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户数据源配置表';

-- 租户业务配置表
CREATE TABLE IF NOT EXISTS tenant_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    tenant_id VARCHAR(32) NOT NULL COMMENT '租户ID',
    config_key VARCHAR(100) NOT NULL COMMENT '配置键',
    config_value TEXT COMMENT '配置值',
    config_type VARCHAR(50) COMMENT '配置类型',
    description VARCHAR(200) COMMENT '配置描述',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_tenant_config (tenant_id, config_key)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='租户业务配置表';

-- 插入示例租户数据
INSERT INTO tenant_info (tenant_id, tenant_name, status, parent_tenant_id, contact_person, contact_phone)
VALUES 
    ('tenant_00', '集团总部', 'ACTIVE', NULL, '张总', '13800000000'),
    ('tenant_01', '华东分公司', 'ACTIVE', 'tenant_00', '李经理', '13800000001'),
    ('tenant_02', '华北分公司', 'ACTIVE', 'tenant_00', '王经理', '13800000002');

-- 插入示例数据源配置
INSERT INTO tenant_datasource (tenant_id, db_name, jdbc_url, username, password)
VALUES 
    ('tenant_00', 'finance_tenant_00', 'jdbc:mysql://localhost:3306/finance_tenant_00?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai', 'root', 'root'),
    ('tenant_01', 'finance_tenant_01', 'jdbc:mysql://localhost:3306/finance_tenant_01?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai', 'root', 'root'),
    ('tenant_02', 'finance_tenant_02', 'jdbc:mysql://localhost:3306/finance_tenant_02?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai', 'root', 'root');
