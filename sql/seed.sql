-- 示例数据：几条分类和商品，方便启动后立刻有东西可看。
USE mall_product;

INSERT INTO pms_category (id, name, parent_id, sort, create_time) VALUES
    (1, '数码电子', 0, 1, NOW()),
    (2, '图书', 0, 2, NOW()),
    (3, '家居', 0, 3, NOW());

INSERT INTO pms_product (category_id, name, subtitle, price, stock, sales, status, cover, detail, create_time, update_time) VALUES
    (1, '机械键盘 87 键', '青轴 / 白光', 299.00, 100, 12, 1, '', '一把适合敲代码的键盘', NOW(), NOW()),
    (1, '无线鼠标', '轻量 / 静音', 99.00, 200, 30, 1, '', '日常办公够用', NOW(), NOW()),
    (2, '《深入理解 Java 虚拟机》', '第3版', 89.00, 50, 8, 1, '', 'JVM 经典', NOW(), NOW()),
    (3, '北欧风台灯', '护眼 / 三档调光', 159.00, 80, 5, 1, '', '看书写字都合适', NOW(), NOW());
