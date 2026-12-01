-- Cập nhật cột pro_img của bảng products thành 'products/1' đến 'products/50'
-- Hỗ trợ mọi số lượng sản phẩm và mọi giá trị pro_id (MySQL 8.0+)

UPDATE `products` p
JOIN (
    SELECT
        `pro_id`,
        ((ROW_NUMBER() OVER (ORDER BY `pro_id`) - 1) % 50) + 1 AS img_index
    FROM `products`
) ranked ON p.`pro_id` = ranked.`pro_id`
SET p.`pro_img` = CONCAT('products/', ranked.img_index);
