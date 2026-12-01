-- =====================================================================
-- 1. MENU ITEMS
-- =====================================================================
INSERT INTO menu_items (item_id, name, beverage_group, base_price_ron, active_discount_pct) VALUES
('MENU-ESP', 'Double Espresso', 'ESPRESSO', 14.00, 0),
('MENU-FLAT', 'Flat White', 'ESPRESSO', 19.00, 0),
('MENU-OAT-LATTE', 'Oat Milk Latte', 'ESPRESSO', 22.00, 0),
('MENU-V60', 'V60 Pour Over (Ethiopia)', 'FILTER', 21.00, 0),
('MENU-DECAF-CAP', 'Decaf Cappuccino', 'DECAF', 19.00, 0),
('MENU-MATCHA', 'Ceremonial Matcha Latte', 'MATCHA', 24.00, 0),
('MENU-HOJICHA', 'Iced Hojicha Soy Latte', 'TEA', 22.00, 0),
('MENU-COCOA', 'Single-Origin Hot Chocolate', 'COCOA', 20.00, 0)
ON CONFLICT (item_id) DO NOTHING;

-- =====================================================================
-- 2. INGREDIENT BATCHES (Fresh + At-Risk for Member 3's Agent)
-- =====================================================================
INSERT INTO ingredient_batches (batch_id, cafe_id, name, category, remaining_quantity, roast_or_open_date, expiry_date) VALUES
-- CAFE-UNIRII (contains AT-RISK coffee >21d and milk expiring tomorrow)
('BATCH-ESP-01', 'CAFE-UNIRII', 'Colombia Wild Caturron Espresso', 'ESPRESSO_BEAN', 1800.0, CURRENT_DATE - INTERVAL '24 days', CURRENT_DATE + INTERVAL '60 days'),
('BATCH-FLT-01', 'CAFE-UNIRII', 'Ethiopia Yirgacheffe Washed', 'FILTER_BEAN', 950.0, CURRENT_DATE - INTERVAL '6 days', CURRENT_DATE + INTERVAL '75 days'),
('BATCH-MLK-01', 'CAFE-UNIRII', 'Local Farm Whole Milk 3.5%', 'DAIRY_MILK', 4500.0, CURRENT_DATE - INTERVAL '2 days', CURRENT_DATE + INTERVAL '1 day'),
('BATCH-OAT-01', 'CAFE-UNIRII', 'Barista Oat Milk', 'OAT_MILK', 6000.0, CURRENT_DATE - INTERVAL '1 day', CURRENT_DATE + INTERVAL '5 days'),

-- CAFE-IULIUS (contains AT-RISK matcha >25d, fresh espresso)
('BATCH-ESP-02', 'CAFE-IULIUS', 'Brazil Fazenda Espresso', 'ESPRESSO_BEAN', 2500.0, CURRENT_DATE - INTERVAL '5 days', CURRENT_DATE + INTERVAL '80 days'),
('BATCH-MAT-01', 'CAFE-IULIUS', 'Uji Ceremonial Matcha Tin', 'MATCHA_TIN', 140.0, CURRENT_DATE - INTERVAL '27 days', CURRENT_DATE + INTERVAL '30 days'),
('BATCH-SOY-01', 'CAFE-IULIUS', 'Barista Soy Milk', 'SOY_MILK', 5000.0, CURRENT_DATE - INTERVAL '1 day', CURRENT_DATE + INTERVAL '6 days'),

-- CAFE-COMPLEX (contains AT-RISK filter >21d, fresh decaf & cocoa)
('BATCH-FLT-02', 'CAFE-COMPLEX', 'Kenya AA Nyeri Filter', 'FILTER_BEAN', 1200.0, CURRENT_DATE - INTERVAL '23 days', CURRENT_DATE + INTERVAL '60 days'),
('BATCH-DEC-01', 'CAFE-COMPLEX', 'Colombia Sugarcane Decaf', 'DECAF_BEAN', 800.0, CURRENT_DATE - INTERVAL '8 days', CURRENT_DATE + INTERVAL '70 days'),
('BATCH-TEA-01', 'CAFE-COMPLEX', 'Kyoto Roasted Hojicha', 'LOOSE_TEA', 400.0, CURRENT_DATE - INTERVAL '10 days', CURRENT_DATE + INTERVAL '120 days'),
('BATCH-COC-01', 'CAFE-COMPLEX', 'Ecuador 70% Dark Cocoa', 'COCOA_BATCH', 1100.0, CURRENT_DATE - INTERVAL '12 days', CURRENT_DATE + INTERVAL '180 days')
ON CONFLICT (batch_id) DO NOTHING;

-- =====================================================================
-- 3. RECIPE LINES (grams / ml per cup)
-- =====================================================================
INSERT INTO recipe_lines (recipe_line_id, menu_item_id, category, quantity_per_cup) VALUES
('REC-ESP-1', 'MENU-ESP', 'ESPRESSO_BEAN', 18.0),
('REC-FLAT-1', 'MENU-FLAT', 'ESPRESSO_BEAN', 18.0),
('REC-FLAT-2', 'MENU-FLAT', 'DAIRY_MILK', 150.0),
('REC-OAT-1', 'MENU-OAT-LATTE', 'ESPRESSO_BEAN', 18.0),
('REC-OAT-2', 'MENU-OAT-LATTE', 'OAT_MILK', 220.0),
('REC-V60-1', 'MENU-V60', 'FILTER_BEAN', 15.0),
('REC-DEC-1', 'MENU-DECAF-CAP', 'DECAF_BEAN', 18.0),
('REC-DEC-2', 'MENU-DECAF-CAP', 'DAIRY_MILK', 160.0),
('REC-MAT-1', 'MENU-MATCHA', 'MATCHA_TIN', 3.0),
('REC-MAT-2', 'MENU-MATCHA', 'SOY_MILK', 200.0),
('REC-HOJ-1', 'MENU-HOJICHA', 'LOOSE_TEA', 4.0),
('REC-HOJ-2', 'MENU-HOJICHA', 'SOY_MILK', 200.0),
('REC-COC-1', 'MENU-COCOA', 'COCOA_BATCH', 25.0),
('REC-COC-2', 'MENU-COCOA', 'DAIRY_MILK', 200.0)
ON CONFLICT (recipe_line_id) DO NOTHING;