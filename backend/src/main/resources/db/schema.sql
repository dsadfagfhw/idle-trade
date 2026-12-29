-- =============================================================
-- 估闲 · AI 二手闲置交易平台 - 数据库初始化脚本
-- 执行方式（docker-compose 启动 MySQL 后）：
--   docker exec -i idletrade-mysql mysql -uroot -proot123 < schema.sql
-- =============================================================

-- 确保连接字符集为 utf8mb4，避免中文乱码
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS idle_trade DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE idle_trade;

CREATE TABLE IF NOT EXISTS `user` (
    `id`          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    `username`    VARCHAR(50)  NOT NULL COMMENT '用户名',
    `password`    VARCHAR(100) NOT NULL COMMENT '密码(BCrypt)',
    `nickname`    VARCHAR(50)  DEFAULT NULL COMMENT '昵称',
    `avatar`      VARCHAR(255) DEFAULT NULL COMMENT '头像URL',
    `phone`       VARCHAR(20)  DEFAULT NULL COMMENT '手机号',
    `status`      TINYINT      NOT NULL DEFAULT 1 COMMENT '状态 1正常 0禁用',
    `deleted`     TINYINT      NOT NULL DEFAULT 0 COMMENT '逻辑删除 0否 1是',
    `create_time` DATETIME     DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME     DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_username` (`username`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='用户表';

CREATE TABLE IF NOT EXISTS `category` (
    `id`        BIGINT      NOT NULL AUTO_INCREMENT,
    `name`      VARCHAR(50) NOT NULL COMMENT '分类名',
    `parent_id` BIGINT      DEFAULT 0 COMMENT '父分类ID',
    `sort`      INT         DEFAULT 0 COMMENT '排序',
    PRIMARY KEY (`id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品分类';

CREATE TABLE IF NOT EXISTS `goods` (
    `id`             BIGINT        NOT NULL AUTO_INCREMENT,
    `user_id`        BIGINT        NOT NULL COMMENT '发布者ID',
    `category_id`    BIGINT        NOT NULL COMMENT '分类ID',
    `title`          VARCHAR(100)  NOT NULL COMMENT '标题',
    `description`    VARCHAR(2000) DEFAULT NULL COMMENT '描述',
    `price`          DECIMAL(10,2) NOT NULL COMMENT '售价',
    `original_price` DECIMAL(10,2) DEFAULT NULL COMMENT '原价',
    `condition`      VARCHAR(20)   DEFAULT NULL COMMENT '成色 NEW/LIKE_NEW/GOOD/FAIR/POOR',
    `images`         VARCHAR(1000) DEFAULT NULL COMMENT '图片URL，逗号分隔',
    `status`         TINYINT       NOT NULL DEFAULT 1 COMMENT '状态 0下架 1在售 2已售',
    `view_count`     INT           NOT NULL DEFAULT 0 COMMENT '浏览量',
    `location`       VARCHAR(100)  DEFAULT NULL COMMENT '交易地点',
    `ai_summary`     TEXT          DEFAULT NULL COMMENT 'AI生成描述',
    `ai_valuation`   TEXT          DEFAULT NULL COMMENT 'AI估价报告JSON',
    `deleted`        TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time`    DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    KEY `idx_user_id` (`user_id`),
    KEY `idx_category_id` (`category_id`),
    KEY `idx_status` (`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='商品表';

CREATE TABLE IF NOT EXISTS `favorite` (
    `id`          BIGINT   NOT NULL AUTO_INCREMENT,
    `user_id`     BIGINT   NOT NULL COMMENT '用户ID',
    `goods_id`    BIGINT   NOT NULL COMMENT '商品ID',
    `create_time` DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_user_goods` (`user_id`, `goods_id`),
    KEY `idx_user_id` (`user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表';

CREATE TABLE IF NOT EXISTS `orders` (
    `id`          BIGINT        NOT NULL AUTO_INCREMENT,
    `order_no`    VARCHAR(40)   NOT NULL COMMENT '订单号',
    `goods_id`    BIGINT        NOT NULL COMMENT '商品ID',
    `buyer_id`    BIGINT        NOT NULL COMMENT '买家ID',
    `seller_id`   BIGINT        NOT NULL COMMENT '卖家ID',
    `price`       DECIMAL(10,2) NOT NULL COMMENT '成交价',
    `status`      TINYINT       NOT NULL DEFAULT 0 COMMENT '状态 0待付款 1已付款 2已发货 3已完成 4已取消',
    `remark`      VARCHAR(500)  DEFAULT NULL COMMENT '买家留言',
    `deleted`     TINYINT       NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME      DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    `update_time` DATETIME      DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (`id`),
    UNIQUE KEY `uk_order_no` (`order_no`),
    KEY `idx_buyer_id` (`buyer_id`),
    KEY `idx_seller_id` (`seller_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单表';

CREATE TABLE IF NOT EXISTS `message` (
    `id`          BIGINT         NOT NULL AUTO_INCREMENT,
    `sender_id`   BIGINT         NOT NULL COMMENT '发送者ID',
    `receiver_id` BIGINT         NOT NULL COMMENT '接收者ID',
    `goods_id`    BIGINT         NOT NULL COMMENT '关联商品ID',
    `content`     VARCHAR(2000)  NOT NULL COMMENT '消息内容',
    `is_read`     TINYINT        NOT NULL DEFAULT 0 COMMENT '是否已读 0否 1是',
    `deleted`     TINYINT        NOT NULL DEFAULT 0 COMMENT '逻辑删除',
    `create_time` DATETIME       DEFAULT CURRENT_TIMESTAMP COMMENT '发送时间',
    PRIMARY KEY (`id`),
    KEY `idx_sender_id` (`sender_id`),
    KEY `idx_receiver_id` (`receiver_id`),
    KEY `idx_goods_id` (`goods_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='聊天消息表';

INSERT INTO `category` (`name`, `parent_id`, `sort`) VALUES
('数码', 0, 1),
('图书', 0, 2),
('服饰', 0, 3),
('美妆', 0, 4),
('家居', 0, 5),
('运动', 0, 6),
('潮玩', 0, 7),
('其他', 0, 8);
