USE `share-resource`;

ALTER TABLE `resource` ADD COLUMN `view_count` int DEFAULT 0 COMMENT 'browse count' AFTER `status`;
ALTER TABLE `resource` ADD COLUMN `download_count` int DEFAULT 0 COMMENT 'download count' AFTER `view_count`;

CREATE TABLE IF NOT EXISTS `visit_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'pk',
  `page` varchar(50) DEFAULT NULL COMMENT 'page',
  `user_id` bigint DEFAULT NULL COMMENT 'user id',
  `ip` varchar(50) DEFAULT NULL COMMENT 'ip',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  PRIMARY KEY (`id`),
  KEY `idx_create_time` (`create_time`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='visit log';

CREATE TABLE IF NOT EXISTS `download_log` (
  `id` bigint NOT NULL AUTO_INCREMENT COMMENT 'pk',
  `user_id` bigint DEFAULT NULL COMMENT 'user id',
  `resource_id` bigint DEFAULT NULL COMMENT 'resource id',
  `create_time` datetime DEFAULT CURRENT_TIMESTAMP COMMENT 'create time',
  PRIMARY KEY (`id`),
  KEY `idx_create_time` (`create_time`),
  KEY `idx_resource_id` (`resource_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_general_ci COMMENT='download log';
