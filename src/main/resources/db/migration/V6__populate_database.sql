-- Add categories; the category_id values below assume this table is empty.
INSERT INTO categories (name)
VALUES ('Fruit'),
       ('Vegetables'),
       ('Dairy'),
       ('Bakery'),
       ('Meat'),
       ('Pantry'),
       ('Beverages'),
       ('Frozen Foods'),
       ('Snacks'),
       ('Household');

-- Add 10 products, one in each category.
INSERT INTO products (name, price, `description`, category_id)
VALUES ('Gala Apples, 1 kg', 3.99, 'Crisp, sweet apples sold in a 1 kg bag.', 1),
       ('Baby Spinach, 142 g', 4.49, 'Washed tender baby spinach leaves, ready to serve.', 2),
       ('Whole Milk, 2 L', 4.29, 'Fresh 2% dairy milk in a 2 litre carton.', 3),
       ('Sourdough Bread, 600 g', 5.99, 'Crusty sliced sourdough loaf baked with a slow-fermented starter.', 4),
       ('Boneless Chicken Breast, 500 g', 9.49, 'Fresh boneless, skinless chicken breast portions.', 5),
       ('Extra Virgin Olive Oil, 500 ml', 12.99, 'Cold-extracted olive oil for cooking, dressings, and dipping.', 6),
       ('Orange Juice, 1.5 L', 5.49, 'Chilled orange juice with no added sugar.', 7),
       ('Frozen Blueberries, 600 g', 7.99, 'Individually quick-frozen blueberries for smoothies and baking.', 8),
       ('Sea Salt Potato Chips, 200 g', 3.49, 'Crispy potato chips seasoned with sea salt.', 9),
       ('Laundry Detergent, 1.5 L', 11.99, 'Concentrated liquid detergent for everyday laundry.', 10);