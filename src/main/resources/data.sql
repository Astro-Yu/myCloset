DELETE
FROM outfit_items;
DELETE
FROM items;
DELETE
FROM outfit;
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
INSERT INTO items (id, name, category, created_at, updated_at, deleted_at)
VALUES (101, 'White T-shirt', 0, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (102, 'Blue Denim Shirt', 0, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (103, 'Striped Polo', 0, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (104, 'Black Hoodie', 0, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (105, 'Summer Blouse', 0, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Bottoms (category 1)
INSERT INTO items (id, name, category, created_at, updated_at, deleted_at)
VALUES (201, 'Blue Jeans', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (202, 'Black Slacks', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (203, 'Khaki Shorts', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (204, 'Grey Sweatpants', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (205, 'Denim Skirt', 1, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Shoes (category 2)
INSERT INTO items (id, name, category, created_at, updated_at, deleted_at)
VALUES (301, 'White Sneakers', 2, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (302, 'Brown Leather Shoes', 2, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (303, 'Black Boots', 2, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (304, 'Sandals', 2, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (305, 'Running Shoes', 2, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Accessories (category 3)
INSERT INTO items (id, name, category, created_at, updated_at, deleted_at)
VALUES (401, 'Leather Belt', 3, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (402, 'Sunglasses', 3, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (403, 'Silver Necklace', 3, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (404, 'Baseball Cap', 3, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL),
       (405, 'Watch', 3, CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Insert Outfits
INSERT INTO outfit (id, name, created_at, updated_at, deleted_at)
VALUES (1, 'Casual Summer Look', CURRENT_TIMESTAMP(), CURRENT_TIMESTAMP(), NULL);

-- Link Items to Outfit
-- Outfit: Casual Summer Look (id: 1)
-- Items: White T-shirt (id: 101), Blue Jeans (id: 201), White Sneakers (id: 301), Sunglasses (id: 402)
INSERT INTO outfit_items (id, outfit_id, item_id)
VALUES (1, 1, 101),
       (2, 1, 201),
       (3, 1, 301),
       (4, 1, 402);
