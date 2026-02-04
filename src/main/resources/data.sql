DELETE
FROM outfit_items;
DELETE
FROM items;
DELETE
FROM outfits;
DELETE
FROM tag;


-- Insert Tags
INSERT INTO tag (id, name)
VALUES (1, 'Casual'),
       (2, 'Formal'),
       (3, 'Summer'),
       (4, 'Winter'),
       (5, 'Sporty');

-- INSERT INTO users (id, nickname, email, password)
-- VALUES (1, 'kim', 'ggg@gmail.com', '1234');

-- Insert Items

-- Tops (category 0)
INSERT INTO items (name, category, user_id, created_at, updated_at, deleted_at)
VALUES ('White T-shirt', 'TOP', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Blue Denim Shirt', 'TOP', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Striped Polo', 'TOP', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Black Hoodie', 'TOP', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Summer Blouse', 'TOP', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Bottoms (category 1)
INSERT INTO items (name, category, user_id, created_at, updated_at, deleted_at)
VALUES ('Blue Jeans', 'BOTTOM', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Black Slacks', 'BOTTOM', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Khaki Shorts', 'BOTTOM', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Grey Sweatpants', 'BOTTOM', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Denim Skirt', 'BOTTOM', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Shoes (category 2)
INSERT INTO items (name, category, user_id, created_at, updated_at, deleted_at)
VALUES ('White Sneakers', 'SHOES', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Brown Leather Shoes', 'SHOES', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Black Boots', 'SHOES', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Sandals', 'SHOES', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Running Shoes', 'SHOES', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Accessories (category 3)
INSERT INTO items (name, category, user_id, created_at, updated_at, deleted_at)
VALUES ('Leather Belt', 'ACCESSORY', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Sunglasses', 'ACCESSORY', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Silver Necklace', 'ACCESSORY', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Baseball Cap', 'ACCESSORY', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Watch', 'ACCESSORY', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Insert Outfits
INSERT INTO outfits (name, user_id, created_at, updated_at, deleted_at)
VALUES ('Casual Summer Look', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Link Items to Outfit
-- Outfit: Casual Summer Look (id: 1)
-- Items: White T-shirt (id: 101), Blue Jeans (id: 201), White Sneakers (id: 301), Sunglasses (id: 402)
INSERT INTO outfit_items (outfit_id, item_id)
VALUES (1, 101),
       (1, 201),
       (1, 301),
       (1, 402);
