CREATE TABLE IF NOT EXISTS oms_order (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_no     VARCHAR(32) NOT NULL,
    user_id      BIGINT NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    status       INT DEFAULT 0,
    pay_time     TIMESTAMP,
    create_time  TIMESTAMP,
    update_time  TIMESTAMP
);

CREATE TABLE IF NOT EXISTS oms_order_item (
    id           BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id     BIGINT NOT NULL,
    product_id   BIGINT NOT NULL,
    product_name VARCHAR(128),
    price        DECIMAL(10, 2),
    quantity     INT,
    cover        VARCHAR(255)
);
