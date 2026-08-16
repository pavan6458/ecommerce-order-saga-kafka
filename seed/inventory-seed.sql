-- Seed data for the INVENTORY database (${INVENTORY_DB_URL}).
--
-- Run AFTER the inventory service has started at least once — ddl-auto: update creates the
-- tables. This script only inserts rows; it never creates or alters schema.
--
-- Re-runnable: every statement is guarded with ON CONFLICT DO NOTHING.
--
-- products.id is a String (not a UUID). The 'PRD-' prefix keeps these rows clear of the
-- Hibernate sequence generator, which hands out plain numeric ids ('1', '2', ...).
-- These same ids are what orders.order_items.product_id must carry — see orders-seed.sql.

BEGIN;

-- ---------------------------------------------------------------------------
-- products
-- ---------------------------------------------------------------------------
INSERT INTO products (id, sku, name, description, price, active, created_at, updated_at, version)
VALUES
    ('PRD-1001', 'SKU-KB-001', 'Mechanical Keyboard TKL',
     'Hot-swappable tenkeyless board, brown switches.',           4999.00, true,  now(), now(), 0),
    ('PRD-1002', 'SKU-MS-002', 'Wireless Ergonomic Mouse',
     'Vertical grip, 2.4GHz + Bluetooth.',                        1499.00, true,  now(), now(), 0),
    ('PRD-1003', 'SKU-HP-003', 'Noise Cancelling Headphones',
     'Over-ear ANC, 40h battery.',                                8999.00, true,  now(), now(), 0),
    ('PRD-1004', 'SKU-MN-004', '27-inch 4K IPS Monitor',
     '3840x2160, 60Hz, USB-C power delivery.',                   27999.00, true,  now(), now(), 0),
    ('PRD-1005', 'SKU-DK-005', 'Standing Desk 120cm',
     'DISCONTINUED — kept inactive on purpose, see note below.', 15999.00, false, now(), now(), 0)
ON CONFLICT (id) DO NOTHING;

-- ---------------------------------------------------------------------------
-- inventory  (one row per seller offer; a product can be offered by several sellers)
--
-- offer_id is the key the saga actually decrements against — InventoryService.decreaseStock
-- looks rows up by offer_id, NOT by inventory.id.
-- ---------------------------------------------------------------------------
INSERT INTO inventory (id, product_id, offer_id, quantity, min_stock_quantity, created_at, updated_at, version)
VALUES
    -- Happy path: plenty of stock, two competing sellers for the same product.
    ('a0000000-0000-4000-8000-000000000001', 'PRD-1001', 'b0000000-0000-4000-8000-000000000001', 120, 20, now(), now(), 0),
    ('a0000000-0000-4000-8000-000000000002', 'PRD-1001', 'b0000000-0000-4000-8000-000000000002',  45, 10, now(), now(), 0),

    -- Low stock: quantity <= min_stock_quantity, so this row shows up in findLowStock().
    ('a0000000-0000-4000-8000-000000000003', 'PRD-1002', 'b0000000-0000-4000-8000-000000000003',   8, 25, now(), now(), 0),

    -- First offer is sold out, second still has stock. Exercises the
    -- .filter(quantity > 0).findFirst() branch in OrderMessageListenerImpl.
    ('a0000000-0000-4000-8000-000000000004', 'PRD-1003', 'b0000000-0000-4000-8000-000000000004',   0,  5, now(), now(), 0),
    ('a0000000-0000-4000-8000-000000000005', 'PRD-1003', 'b0000000-0000-4000-8000-000000000005',  60,  5, now(), now(), 0),

    -- Small stock: order 3 (1 unit) succeeds, a bulk order fails the quantity guard.
    ('a0000000-0000-4000-8000-000000000006', 'PRD-1004', 'b0000000-0000-4000-8000-000000000006',  15,  5, now(), now(), 0),

    -- Stock exists but the product is inactive: the EXISTS clause in the guarded UPDATE
    -- rejects the decrement, and decreaseStock raises InactiveProductException.
    ('a0000000-0000-4000-8000-000000000007', 'PRD-1005', 'b0000000-0000-4000-8000-000000000007',  30,  5, now(), now(), 0)
ON CONFLICT (id) DO NOTHING;

COMMIT;

-- ---------------------------------------------------------------------------
-- Verify
-- ---------------------------------------------------------------------------
-- SELECT p.id, p.sku, p.name, p.active, i.offer_id, i.quantity, i.min_stock_quantity
-- FROM products p
-- JOIN inventory i ON i.product_id = p.id
-- ORDER BY p.id, i.offer_id;

-- Low-stock report (should return the PRD-1002 offer):
-- SELECT * FROM inventory WHERE quantity <= min_stock_quantity;
