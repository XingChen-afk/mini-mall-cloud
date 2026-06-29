-- mini-mall-cloud 建库建表脚本（MySQL 8.x）
-- 每个服务一个独立的库，符合微服务「库隔离」的习惯。

-- ============ 用户库 ============
CREATE DATABASE IF NOT EXISTS mall_user DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mall_user;

CREATE TABLE IF NOT EXISTS ums_user (
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    username    VARCHAR(32)  NOT NULL COMMENT '用户名',
    password    VARCHAR(100) NOT NULL COMMENT 'BCrypt 加密后的密码',
    nickname    VARCHAR(32)           DEFAULT NULL COMMENT '昵称',
    phone       VARCHAR(20)           DEFAULT NULL COMMENT '手机号',
    status      INT          NOT NULL DEFAULT 1 COMMENT '1正常 0禁用',
    create_time DATETIME              DEFAULT NULL,
    update_time DATETIME              DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_username (username)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '用户表';

-- ============ 商品库 ============
CREATE DATABASE IF NOT EXISTS mall_product DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mall_product;

CREATE TABLE IF NOT EXISTS pms_category (
    id          BIGINT      NOT NULL AUTO_INCREMENT,
    name        VARCHAR(64) NOT NULL COMMENT '分类名',
    parent_id   BIGINT      NOT NULL DEFAULT 0 COMMENT '父分类，顶级为0',
    sort        INT         NOT NULL DEFAULT 0 COMMENT '排序',
    create_time DATETIME             DEFAULT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品分类';

CREATE TABLE IF NOT EXISTS pms_product (
    id          BIGINT         NOT NULL AUTO_INCREMENT,
    category_id BIGINT                  DEFAULT NULL,
    name        VARCHAR(128)   NOT NULL COMMENT '商品名',
    subtitle    VARCHAR(255)            DEFAULT NULL COMMENT '副标题',
    price       DECIMAL(10, 2) NOT NULL COMMENT '价格',
    stock       INT            NOT NULL DEFAULT 0 COMMENT '库存',
    sales       INT            NOT NULL DEFAULT 0 COMMENT '销量',
    status      INT            NOT NULL DEFAULT 1 COMMENT '1上架 0下架',
    cover       VARCHAR(255)            DEFAULT NULL COMMENT '封面图',
    detail      TEXT                    COMMENT '图文详情',
    create_time DATETIME                DEFAULT NULL,
    update_time DATETIME                DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_category (category_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '商品表';

-- ============ 订单库 ============
CREATE DATABASE IF NOT EXISTS mall_order DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE mall_order;

CREATE TABLE IF NOT EXISTS oms_order (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    order_no     VARCHAR(32)    NOT NULL COMMENT '订单号',
    user_id      BIGINT         NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL COMMENT '订单金额',
    status       INT            NOT NULL DEFAULT 0 COMMENT '0待付款 1已付款 2已发货 3已完成 4已取消',
    pay_time     DATETIME                DEFAULT NULL,
    create_time  DATETIME                DEFAULT NULL,
    update_time  DATETIME                DEFAULT NULL,
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user (user_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单表';

CREATE TABLE IF NOT EXISTS oms_order_item (
    id           BIGINT         NOT NULL AUTO_INCREMENT,
    order_id     BIGINT         NOT NULL,
    product_id   BIGINT         NOT NULL,
    product_name VARCHAR(128)            DEFAULT NULL COMMENT '下单时商品名快照',
    price        DECIMAL(10, 2)          DEFAULT NULL COMMENT '下单时单价快照',
    quantity     INT                     DEFAULT NULL,
    cover        VARCHAR(255)            DEFAULT NULL,
    PRIMARY KEY (id),
    KEY idx_order (order_id)
) ENGINE = InnoDB DEFAULT CHARSET = utf8mb4 COMMENT = '订单明细表';
