-- 资源下载管理系统数据库初始化脚本
-- 数据库：share-resource

CREATE DATABASE IF NOT EXISTS `share-resource` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE `share-resource`;

-- 用户表
CREATE TABLE IF NOT EXISTS `user` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `phone` varchar(20) NOT NULL COMMENT '手机号',
  `wechat_no` varchar(50) DEFAULT NULL COMMENT '微信号',
  `user_type` tinyint DEFAULT 0 COMMENT '用户类型：0-注册用户，1-付费会员',
  `status` tinyint DEFAULT 1 COMMENT '用户状态：0-禁用，1-正常',
  `register_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '注册时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_phone` (`phone`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='用户表';

-- 管理员表
CREATE TABLE IF NOT EXISTS `admin` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `username` varchar(50) NOT NULL COMMENT '账号',
  `password` varchar(100) NOT NULL COMMENT '密码',
  `name` varchar(50) DEFAULT NULL COMMENT '姓名',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='管理员表';

-- 资源分类表
CREATE TABLE IF NOT EXISTS `resource_category` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `category_name` varchar(100) NOT NULL COMMENT '分类名称',
  `sort` int DEFAULT 0 COMMENT '排序',
  `status` tinyint DEFAULT 1 COMMENT '状态：0-禁用，1-启用',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资源分类表';

-- 资源表
CREATE TABLE IF NOT EXISTS `resource` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `title` varchar(200) NOT NULL COMMENT '资源标题',
  `category_id` bigint NOT NULL COMMENT '分类ID',
  `main_image` varchar(500) DEFAULT NULL COMMENT '资源主图',
  `description` text COMMENT '资源描述',
  `download_url` varchar(500) DEFAULT NULL COMMENT '下载地址',
  `show_time` date DEFAULT NULL COMMENT '展示时间',
  `status` tinyint DEFAULT 0 COMMENT '上架状态：0-下架，1-上架',
  `view_count` int DEFAULT 0 COMMENT '浏览次数',
  `download_count` int DEFAULT 0 COMMENT '下载次数',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_category_id` (`category_id`),
  KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='资源表';

-- 系统配置表
CREATE TABLE IF NOT EXISTS `system_config` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `config_key` varchar(100) NOT NULL COMMENT '配置键',
  `config_value` text COMMENT '配置值',
  `config_desc` varchar(200) DEFAULT NULL COMMENT '配置描述',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_config_key` (`config_key`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='系统配置表';

-- 订单表（预留）
CREATE TABLE IF NOT EXISTS `order` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `order_no` varchar(50) NOT NULL COMMENT '订单号',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `order_type` tinyint DEFAULT 1 COMMENT '订单类型：1-会员充值',
  `amount` decimal(10,2) DEFAULT NULL COMMENT '订单金额',
  `status` tinyint DEFAULT 0 COMMENT '订单状态：0-待支付，1-已支付，2-已取消',
  `pay_time` datetime DEFAULT NULL COMMENT '支付时间',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `update_time` datetime DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='订单表';

-- 插入默认管理员账号 (账号: admin，密码: 123456，BCrypt加密)
INSERT INTO `admin` (`username`, `password`, `name`) VALUES
('admin', '$2b$10$qil/7cJyB8vbcJw7IXzEueiOeyWgnGymWYhB./FPvnjSOc5nCslOq', '超级管理员')
ON DUPLICATE KEY UPDATE `password` = '$2b$10$qil/7cJyB8vbcJw7IXzEueiOeyWgnGymWYhB./FPvnjSOc5nCslOq';

-- 插入默认资源分类
INSERT INTO `resource_category` (`category_name`, `sort`) VALUES
('创业资源', 1),
('个人提升', 2),
('视频教程', 3),
('电子书籍', 4),
('营销推广', 5)
ON DUPLICATE KEY UPDATE `category_name` = VALUES(`category_name`);

-- 会员记录表
CREATE TABLE IF NOT EXISTS `member_record` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint NOT NULL COMMENT '用户ID',
  `user_phone` varchar(20) DEFAULT NULL COMMENT '用户手机号',
  `order_no` varchar(50) DEFAULT NULL COMMENT '订单号',
  `amount` decimal(10,2) DEFAULT NULL COMMENT '开通金额',
  `remark` varchar(200) DEFAULT NULL COMMENT '备注',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_user_id` (`user_id`),
  KEY `idx_order_no` (`order_no`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='会员开通记录表';

-- 访问日志表
CREATE TABLE IF NOT EXISTS `visit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `page` varchar(50) DEFAULT NULL COMMENT '访问页面',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `ip` varchar(50) DEFAULT NULL COMMENT 'IP地址',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='访问日志表';

-- 下载日志表
CREATE TABLE IF NOT EXISTS `download_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  `user_id` bigint DEFAULT NULL COMMENT '用户ID',
  `resource_id` bigint DEFAULT NULL COMMENT '资源ID',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_resource_id` (`resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='下载日志表';

-- 插入系统配置
INSERT INTO `system_config` (`config_key`, `config_value`, `config_desc`) VALUES
('member_price', '99', '会员价格（元）'),
('member_desc', '添加创哥微信立即成为VIP会员，享无限下载权益！资源每日更新，获取最新创业课程及个人提升教程，一次购买永久有效！', '会员充值说明'),
('contact_info', 'juchuanghui2024', '联系微信号'),
('payment_info', '请添加微信：juchuanghui2024，备注"开通会员"，转账99元即可开通', '付款信息'),
('wechat_app_id', '', '微信支付AppID'),
('wechat_mch_id', '', '微信支付商户号'),
('wechat_api_key', '', '微信支付API密钥'),
('wechat_notify_url', '', '微信支付回调地址'),
('wechat_body', '聚创汇会员充值', '微信支付商品描述')
ON DUPLICATE KEY UPDATE `config_value` = VALUES(`config_value`);
