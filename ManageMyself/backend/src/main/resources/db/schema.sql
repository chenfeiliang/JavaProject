
-- 创建数据库
CREATE DATABASE IF NOT EXISTS finance_system DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE finance_system;

-- 记账分类表
CREATE TABLE IF NOT EXISTS account_category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '分类ID',
    category_name VARCHAR(50) NOT NULL COMMENT '分类名称',
    category_type TINYINT NOT NULL COMMENT '分类类型：1=收入，2=支出',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_delete TINYINT DEFAULT 0 COMMENT '删除标识：0=未删除，1=已删除'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='记账分类表';

-- 记账记录表
CREATE TABLE IF NOT EXISTS account_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '记账记录ID',
    category_id BIGINT NOT NULL COMMENT '关联分类ID',
    amount DECIMAL(10,2) NOT NULL COMMENT '金额',
    record_date DATE NOT NULL COMMENT '记账日期',
    remark VARCHAR(200) DEFAULT NULL COMMENT '备注',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    is_delete TINYINT DEFAULT 0 COMMENT '删除标识：0=未删除，1=已删除',
    INDEX idx_category_id (category_id),
    INDEX idx_record_date (record_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='记账记录表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS system_config (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    config_key VARCHAR(50) NOT NULL COMMENT '配置键',
    config_value VARCHAR(200) DEFAULT NULL COMMENT '配置值',
    remark VARCHAR(200) DEFAULT NULL COMMENT '配置说明'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统配置表';
