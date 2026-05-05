-- Demo seed data for local PostgreSQL.
--
-- Usage:
--   docker exec -i food-ordering-postgres psql -U foodapp -d food_ordering < docs/demo-seed.sql
--
-- Demo password for every seeded account:
--   StrongPassword123
--
-- Seeded accounts:
--   admin@demo.local       ADMIN
--   linh@demo.local        CUSTOMER
--   minh@demo.local        CUSTOMER
--   thao@demo.local        CUSTOMER
--
-- This script uses fixed ids in the 9000 range and upserts by primary key
-- so it can be re-run safely in a local development database.

BEGIN;

WITH demo_password AS (
    SELECT '$2a$10$/gI8/J.OUM0y7i5M1A5k8eIfQ8RsHaDLdegQzNUt6WgBUAo41wAFq'::text AS password_hash
)
INSERT INTO users (id, email, password_hash, full_name, role, created_at)
SELECT *
FROM (
    VALUES
        (9001, 'admin@demo.local', (SELECT password_hash FROM demo_password), 'Demo Admin', 'ADMIN', now() - interval '45 days'),
        (9002, 'linh@demo.local', (SELECT password_hash FROM demo_password), 'Nguyen Ngoc Linh', 'CUSTOMER', now() - interval '12 days'),
        (9003, 'minh@demo.local', (SELECT password_hash FROM demo_password), 'Tran Quang Minh', 'CUSTOMER', now() - interval '8 days'),
        (9004, 'thao@demo.local', (SELECT password_hash FROM demo_password), 'Pham Mai Thao', 'CUSTOMER', now() - interval '2 days')
) AS seeded_users(id, email, password_hash, full_name, role, created_at)
ON CONFLICT (id) DO UPDATE
SET email = EXCLUDED.email,
    password_hash = EXCLUDED.password_hash,
    full_name = EXCLUDED.full_name,
    role = EXCLUDED.role;

INSERT INTO customer_addresses (
    id, user_id, recipient_name, phone_number, street_address, ward, district, city,
    latitude, longitude, default_address, created_at, updated_at
)
VALUES
    (9001, 9002, 'Nguyen Ngoc Linh', '0901000001', '12 Nguyen Trai', 'Ben Thanh', 'District 1', 'Ho Chi Minh City', 10.7728120, 106.6980950, true, now(), now()),
    (9002, 9002, 'Nguyen Ngoc Linh', '0901000001', '88 Dien Bien Phu', 'Da Kao', 'District 1', 'Ho Chi Minh City', 10.7901950, 106.7007610, false, now(), now()),
    (9003, 9003, 'Tran Quang Minh', '0901000002', '45 Phan Xich Long', 'Ward 2', 'Phu Nhuan', 'Ho Chi Minh City', 10.8001630, 106.6829920, true, now(), now()),
    (9004, 9004, 'Pham Mai Thao', '0901000003', '19 Nguyen Van Cu', 'Ward 4', 'District 5', 'Ho Chi Minh City', 10.7552890, 106.6814790, true, now(), now())
ON CONFLICT (id) DO UPDATE
SET recipient_name = EXCLUDED.recipient_name,
    phone_number = EXCLUDED.phone_number,
    street_address = EXCLUDED.street_address,
    ward = EXCLUDED.ward,
    district = EXCLUDED.district,
    city = EXCLUDED.city,
    latitude = EXCLUDED.latitude,
    longitude = EXCLUDED.longitude,
    default_address = EXCLUDED.default_address,
    updated_at = now();

INSERT INTO catalog_categories (id, name, description, display_order, active, created_at, updated_at)
VALUES
    (9001, 'Tra sua', 'Tra sua, tra trai cay, topping ngot cho demo menu.', 1, true, now(), now()),
    (9002, 'Hamburger', 'Burger bo, ga gion, combo nhanh.', 2, true, now(), now()),
    (9003, 'Ga ran', 'Ga ran gion, canh ga cay, ga khong xuong.', 3, true, now(), now()),
    (9004, 'Mon an kem', 'Khoai tay chien, nuggets va mon phu.', 4, true, now(), now())
ON CONFLICT (id) DO UPDATE
SET name = EXCLUDED.name,
    description = EXCLUDED.description,
    display_order = EXCLUDED.display_order,
    active = EXCLUDED.active,
    updated_at = now();

INSERT INTO catalog_products (
    id, category_id, name, description, base_price, image_url, available,
    average_rating, review_count, rating_total, created_at, updated_at
)
VALUES
    (9001, 9001, 'Tra sua tran chau duong den', 'Tra sua kem sua tuoi, tran chau den va syrup duong den.', 39000.00, 'https://images.unsplash.com/photo-1558857563-b371033873b8', true, 4.70, 12, 56, now(), now()),
    (9002, 9001, 'Tra sua matcha dau do', 'Matcha latte voi dau do ngot diu.', 42000.00, 'https://images.unsplash.com/photo-1515823064-d6e0c04616a7', true, 4.50, 8, 36, now(), now()),
    (9003, 9001, 'Tra sua khoai mon', 'Huong khoai mon beo thom, hop voi topping pudding.', 41000.00, 'https://images.unsplash.com/photo-1577805947697-89e18249d767', true, 4.40, 5, 22, now(), now()),
    (9004, 9001, 'Tra dao cam sa', 'Tra dao thanh mat voi cam vang va sa thom.', 35000.00, 'https://images.unsplash.com/photo-1497534446932-c925b458314e', true, 4.60, 7, 32, now(), now()),

    (9011, 9002, 'Classic beef burger', 'Burger bo nuong, pho mai, rau xa lach, ca chua va sot dac biet.', 79000.00, 'https://images.unsplash.com/photo-1568901346375-23c9450c58cd', true, 4.80, 15, 72, now(), now()),
    (9012, 9002, 'Crispy chicken burger', 'Ga gion, xa lach, dua chua va sot mayo cay nhe.', 69000.00, 'https://images.unsplash.com/photo-1606755962773-d324e0a13086', true, 4.50, 11, 50, now(), now()),
    (9013, 9002, 'Double cheese burger', 'Hai lop bo nuong, double cheese va sot BBQ.', 99000.00, 'https://images.unsplash.com/photo-1550547660-d9450f859349', true, 4.90, 10, 49, now(), now()),

    (9021, 9003, 'Ga ran gion 2 mieng', 'Hai mieng ga ran gion, phu hop an ca nhan.', 89000.00, 'https://images.unsplash.com/photo-1562967916-eb82221dfb36', true, 4.60, 14, 64, now(), now()),
    (9022, 9003, 'Canh ga cay 6 mieng', 'Canh ga chien gion phu sot cay.', 99000.00, 'https://images.unsplash.com/photo-1527477396000-e27163b481c2', true, 4.70, 9, 42, now(), now()),
    (9023, 9003, 'Ga popcorn', 'Ga khong xuong cat nho, tien mang di.', 59000.00, 'https://images.unsplash.com/photo-1626645738196-c2a7c87a8f58', true, 4.30, 6, 26, now(), now()),

    (9031, 9004, 'Khoai tay chien', 'Khoai tay chien gion voi muoi bien.', 35000.00, 'https://images.unsplash.com/photo-1573080496219-bb080dd4f877', true, 4.40, 5, 22, now(), now()),
    (9032, 9004, 'Chicken nuggets 6 mieng', 'Nuggets ga an kem sot tuy chon.', 45000.00, 'https://images.unsplash.com/photo-1562967914-608f82629710', true, 4.20, 4, 17, now(), now())
ON CONFLICT (id) DO UPDATE
SET category_id = EXCLUDED.category_id,
    name = EXCLUDED.name,
    description = EXCLUDED.description,
    base_price = EXCLUDED.base_price,
    image_url = EXCLUDED.image_url,
    available = EXCLUDED.available,
    average_rating = EXCLUDED.average_rating,
    review_count = EXCLUDED.review_count,
    rating_total = EXCLUDED.rating_total,
    updated_at = now();

INSERT INTO catalog_product_variants (id, product_id, name, additional_price, available, display_order)
VALUES
    (90001, 9001, 'Size M', 0.00, true, 1),
    (90002, 9001, 'Size L', 8000.00, true, 2),
    (90003, 9001, 'It da', 0.00, true, 3),
    (90004, 9002, 'Size M', 0.00, true, 1),
    (90005, 9002, 'Size L', 9000.00, true, 2),
    (90006, 9003, 'Size M', 0.00, true, 1),
    (90007, 9003, 'Size L', 9000.00, true, 2),
    (90008, 9004, 'Size M', 0.00, true, 1),
    (90009, 9004, 'Size L', 7000.00, true, 2),

    (90101, 9011, 'Burger le', 0.00, true, 1),
    (90102, 9011, 'Combo khoai + nuoc', 39000.00, true, 2),
    (90103, 9012, 'Burger le', 0.00, true, 1),
    (90104, 9012, 'Combo khoai + nuoc', 39000.00, true, 2),
    (90105, 9013, 'Burger le', 0.00, true, 1),
    (90106, 9013, 'Combo khoai + nuoc', 45000.00, true, 2),

    (90201, 9021, 'Vi nguyen ban', 0.00, true, 1),
    (90202, 9021, 'Vi cay Han Quoc', 7000.00, true, 2),
    (90203, 9022, 'Cay vua', 0.00, true, 1),
    (90204, 9022, 'Sieu cay', 5000.00, true, 2),
    (90205, 9023, 'Hop nho', 0.00, true, 1),
    (90206, 9023, 'Hop lon', 30000.00, true, 2),

    (90301, 9031, 'Size M', 0.00, true, 1),
    (90302, 9031, 'Size L', 15000.00, true, 2),
    (90303, 9032, '6 mieng', 0.00, true, 1),
    (90304, 9032, '9 mieng', 22000.00, true, 2)
ON CONFLICT (id) DO UPDATE
SET product_id = EXCLUDED.product_id,
    name = EXCLUDED.name,
    additional_price = EXCLUDED.additional_price,
    available = EXCLUDED.available,
    display_order = EXCLUDED.display_order;

INSERT INTO catalog_product_toppings (id, product_id, name, additional_price, required, available, display_order)
VALUES
    (91001, 9001, 'Tran chau den', 8000.00, false, true, 1),
    (91002, 9001, 'Kem cheese', 12000.00, false, true, 2),
    (91003, 9001, 'Pudding trung', 9000.00, false, true, 3),
    (91004, 9002, 'Dau do them', 9000.00, false, true, 1),
    (91005, 9002, 'Thach tra xanh', 8000.00, false, true, 2),
    (91006, 9003, 'Tran chau trang', 8000.00, false, true, 1),
    (91007, 9003, 'Pudding khoai mon', 10000.00, false, true, 2),
    (91008, 9004, 'Them dao', 9000.00, false, true, 1),
    (91009, 9004, 'Hat chia', 7000.00, false, true, 2),

    (91101, 9011, 'Them pho mai', 10000.00, false, true, 1),
    (91102, 9011, 'Them thit bo', 28000.00, false, true, 2),
    (91103, 9011, 'Sot BBQ', 5000.00, false, true, 3),
    (91104, 9012, 'Them pho mai', 10000.00, false, true, 1),
    (91105, 9012, 'Them ga gion', 25000.00, false, true, 2),
    (91106, 9012, 'Sot cay', 5000.00, false, true, 3),
    (91107, 9013, 'Them pho mai', 10000.00, false, true, 1),
    (91108, 9013, 'Sot BBQ', 5000.00, false, true, 2),

    (91201, 9021, 'Sot mat ong toi', 7000.00, false, true, 1),
    (91202, 9021, 'Sot cay', 7000.00, false, true, 2),
    (91203, 9021, 'Them khoai tay', 25000.00, false, true, 3),
    (91204, 9022, 'Sot ranch', 7000.00, false, true, 1),
    (91205, 9022, 'Sot cay Han Quoc', 9000.00, false, true, 2),
    (91206, 9023, 'Sot mayo', 5000.00, false, true, 1),
    (91207, 9023, 'Sot pho mai', 7000.00, false, true, 2),

    (91301, 9031, 'Sot pho mai', 7000.00, false, true, 1),
    (91302, 9031, 'Bot pho mai', 5000.00, false, true, 2),
    (91303, 9032, 'Sot BBQ', 5000.00, false, true, 1),
    (91304, 9032, 'Sot cay', 5000.00, false, true, 2)
ON CONFLICT (id) DO UPDATE
SET product_id = EXCLUDED.product_id,
    name = EXCLUDED.name,
    additional_price = EXCLUDED.additional_price,
    required = EXCLUDED.required,
    available = EXCLUDED.available,
    display_order = EXCLUDED.display_order;

INSERT INTO carts (id, user_id, created_at, updated_at)
VALUES
    (9001, 9002, now(), now()),
    (9002, 9003, now(), now()),
    (9003, 9004, now(), now())
ON CONFLICT (id) DO UPDATE
SET user_id = EXCLUDED.user_id,
    updated_at = now();

INSERT INTO cart_items (id, cart_id, product_id, variant_id, quantity, created_at, updated_at)
VALUES
    (90001, 9001, 9001, 90002, 2, now(), now()),
    (90002, 9001, 9011, 90102, 1, now(), now()),
    (90003, 9002, 9021, 90202, 1, now(), now())
ON CONFLICT (id) DO UPDATE
SET cart_id = EXCLUDED.cart_id,
    product_id = EXCLUDED.product_id,
    variant_id = EXCLUDED.variant_id,
    quantity = EXCLUDED.quantity,
    updated_at = now();

DELETE FROM cart_item_toppings WHERE cart_item_id IN (90001, 90002, 90003);
INSERT INTO cart_item_toppings (cart_item_id, display_order, topping_id)
VALUES
    (90001, 0, 91001),
    (90001, 1, 91002),
    (90002, 0, 91101),
    (90002, 1, 91103),
    (90003, 0, 91201);

INSERT INTO coupons (
    id, code, normalized_code, discount_type, discount_value, minimum_order_amount,
    maximum_discount_amount, total_usage_limit, per_user_usage_limit, starts_at, ends_at,
    active, created_at, updated_at
)
VALUES
    (9001, 'WELCOME20', 'WELCOME20', 'PERCENTAGE', 20.00, 80000.00, 40000.00, 500, 1, now() - interval '1 day', now() + interval '90 days', true, now(), now()),
    (9002, 'COMBO30K', 'COMBO30K', 'FIXED_AMOUNT', 30000.00, 150000.00, NULL, 300, 3, now() - interval '1 day', now() + interval '60 days', true, now(), now()),
    (9003, 'MILKTEA15', 'MILKTEA15', 'PERCENTAGE', 15.00, 60000.00, 25000.00, 300, 2, now() - interval '1 day', now() + interval '45 days', true, now(), now())
ON CONFLICT (id) DO UPDATE
SET code = EXCLUDED.code,
    normalized_code = EXCLUDED.normalized_code,
    discount_type = EXCLUDED.discount_type,
    discount_value = EXCLUDED.discount_value,
    minimum_order_amount = EXCLUDED.minimum_order_amount,
    maximum_discount_amount = EXCLUDED.maximum_discount_amount,
    total_usage_limit = EXCLUDED.total_usage_limit,
    per_user_usage_limit = EXCLUDED.per_user_usage_limit,
    starts_at = EXCLUDED.starts_at,
    ends_at = EXCLUDED.ends_at,
    active = EXCLUDED.active,
    updated_at = now();

SELECT setval(pg_get_serial_sequence('users', 'id'), greatest((SELECT max(id) FROM users), 1), true);
SELECT setval(pg_get_serial_sequence('customer_addresses', 'id'), greatest((SELECT max(id) FROM customer_addresses), 1), true);
SELECT setval(pg_get_serial_sequence('catalog_categories', 'id'), greatest((SELECT max(id) FROM catalog_categories), 1), true);
SELECT setval(pg_get_serial_sequence('catalog_products', 'id'), greatest((SELECT max(id) FROM catalog_products), 1), true);
SELECT setval(pg_get_serial_sequence('catalog_product_variants', 'id'), greatest((SELECT max(id) FROM catalog_product_variants), 1), true);
SELECT setval(pg_get_serial_sequence('catalog_product_toppings', 'id'), greatest((SELECT max(id) FROM catalog_product_toppings), 1), true);
SELECT setval(pg_get_serial_sequence('carts', 'id'), greatest((SELECT max(id) FROM carts), 1), true);
SELECT setval(pg_get_serial_sequence('cart_items', 'id'), greatest((SELECT max(id) FROM cart_items), 1), true);
SELECT setval(pg_get_serial_sequence('coupons', 'id'), greatest((SELECT max(id) FROM coupons), 1), true);

COMMIT;
