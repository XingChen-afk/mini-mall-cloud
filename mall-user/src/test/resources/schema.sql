CREATE TABLE IF NOT EXISTS ums_user (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    username    VARCHAR(32)  NOT NULL,
    password    VARCHAR(100) NOT NULL,
    nickname    VARCHAR(32),
    phone       VARCHAR(20),
    status      INT DEFAULT 1,
    create_time TIMESTAMP,
    update_time TIMESTAMP
);
