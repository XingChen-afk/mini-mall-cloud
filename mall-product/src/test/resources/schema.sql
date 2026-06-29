CREATE TABLE IF NOT EXISTS pms_category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    name        VARCHAR(64) NOT NULL,
    parent_id   BIGINT DEFAULT 0,
    sort        INT DEFAULT 0,
    create_time TIMESTAMP
);

CREATE TABLE IF NOT EXISTS pms_product (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT,
    name        VARCHAR(128) NOT NULL,
    subtitle    VARCHAR(255),
    price       DECIMAL(10, 2) NOT NULL,
    stock       INT DEFAULT 0,
    sales       INT DEFAULT 0,
    status      INT DEFAULT 1,
    cover       VARCHAR(255),
    detail      CLOB,
    create_time TIMESTAMP,
    update_time TIMESTAMP
);
