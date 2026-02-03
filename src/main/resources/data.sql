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

-- Insert Items
-- Categories: TOP(0), BOTTOM(1), SHOES(2), ACCESSORY(3)

-- Tops (category 0)
INSERT INTO items (name, category, created_at, updated_at, deleted_at)
VALUES ('White T-shirt', 'TOP', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Blue Denim Shirt', 'TOP', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Striped Polo', 'TOP', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Black Hoodie', 'TOP', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Summer Blouse', 'TOP', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Bottoms (category 1)
INSERT INTO items (name, category, created_at, updated_at, deleted_at)
VALUES ('Blue Jeans', 'BOTTOM', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Black Slacks', 'BOTTOM', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Khaki Shorts', 'BOTTOM', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Grey Sweatpants', 'BOTTOM', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Denim Skirt', 'BOTTOM', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Shoes (category 2)
INSERT INTO items (name, category, created_at, updated_at, deleted_at)
VALUES ('White Sneakers', 'SHOES', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Brown Leather Shoes', 'SHOES', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Black Boots', 'SHOES', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Sandals', 'SHOES', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Running Shoes', 'SHOES', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Accessories (category 3)
INSERT INTO items (name, category, created_at, updated_at, deleted_at)
VALUES ('Leather Belt', 'ACCESSORY', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Sunglasses', 'ACCESSORY', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Silver Necklace', 'ACCESSORY', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Baseball Cap', 'ACCESSORY', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       ('Watch', 'ACCESSORY', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Insert Outfits
INSERT INTO outfits (name, created_at, updated_at, deleted_at)
VALUES ('Casual Summer Look', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Link Items to Outfit
-- Outfit: Casual Summer Look (id: 1)
-- Items: White T-shirt (id: 101), Blue Jeans (id: 201), White Sneakers (id: 301), Sunglasses (id: 402)
INSERT INTO outfit_items (outfit_id, item_id)
VALUES (1, 101),
       (1, 201),
       (1, 301),
       (1, 402);
