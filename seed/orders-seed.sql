-- Seed data for the ORDERS database (${ORDERS_DB_URL}).
--
-- Run AFTER the orders service has started at least once — ddl-auto: update creates the tables.
-- Re-runnable: every statement is guarded with ON CONFLICT DO NOTHING.
--
-- order_items.product_id holds the SAME string ids seeded in inventory-seed.sql ('PRD-100x').
-- There is no foreign key across that boundary and there must not be one — the two services
-- own separate databases. The string value IS the contract, which is exactly why the saga
-- exists: nothing but the event flow keeps these two stores agreeing.
--
-- Statuses come from com.ecommerce.orders.domain.OrderStatus and must respect the transition
-- table there; the values below are all legal resting states.

BEGIN;

-- ---------------------------------------------------------------------------
-- orders
--
-- shipping_address is a JSONB snapshot deserialized into the ShippingAddress record.
-- recipientName, line1, city, postalCode and countryCode are mandatory — the record's
-- compact constructor throws if any is null or blank, so a row missing one of them will
-- blow up on read, not on insert.
-- ---------------------------------------------------------------------------
INSERT INTO orders (id, order_number, customer_id, status, total_amount, currency,
                    shipping_address, created_at, updated_at, version, correlation_id)
VALUES
    -- Order 1: two line items, freshly created, awaiting the inventory step.
    ('d0000000-0000-4000-8000-000000000001', 'ORD-20260816-A1B2C3D4',
     'c0000000-0000-4000-8000-000000000001', 'PENDING', 11497.00, 'INR',
     '{"recipientName":"Asha Menon","phone":"+919845012345","line1":"12 Brigade Road","line2":"Apt 4B","city":"Bengaluru","state":"Karnataka","postalCode":"560001","countryCode":"IN"}'::jsonb,
     now(), now(), 0, 'e0000000-0000-4000-8000-000000000001'),

    -- Order 2: single item for the product whose first seller offer is sold out.
    ('d0000000-0000-4000-8000-000000000002', 'ORD-20260816-E5F6A7B8',
     'c0000000-0000-4000-8000-000000000002', 'PENDING', 26997.00, 'INR',
     '{"recipientName":"Rahul Iyer","phone":"+919812345678","line1":"88 MG Road","line2":null,"city":"Pune","state":"Maharashtra","postalCode":"411001","countryCode":"IN"}'::jsonb,
     now(), now(), 0, 'e0000000-0000-4000-8000-000000000002'),

    -- Order 3: further along the saga, so status queries return something non-trivial.
    ('d0000000-0000-4000-8000-000000000003', 'ORD-20260816-C9D0E1F2',
     'c0000000-0000-4000-8000-000000000001', 'INVENTORY_RESERVED', 27999.00, 'INR',
     '{"recipientName":"Asha Menon","phone":"+919845012345","line1":"12 Brigade Road","line2":"Apt 4B","city":"Bengaluru","state":"Karnataka","postalCode":"560001","countryCode":"IN"}'::jsonb,
     now(), now(), 1, 'e0000000-0000-4000-8000-000000000003')
ON CONFLICT (id) DO NOTHING;

-- ---------------------------------------------------------------------------
-- order_items
--
-- unit_price is a snapshot at purchase time and deliberately matches products.price in the
-- inventory seed today; it is NOT required to stay in sync afterwards.
-- total_price = quantity * unit_price, and the per-order sum must equal orders.total_amount.
-- ---------------------------------------------------------------------------
INSERT INTO order_items (id, order_id, product_id, product_name, quantity, unit_price, total_price, created_at)
VALUES
    -- Order 1 -> 4999.00*2 + 1499.00*1 = 11497.00
    ('f0000000-0000-4000-8000-000000000001', 'd0000000-0000-4000-8000-000000000001',
     'PRD-1001', 'Mechanical Keyboard TKL',      2,  4999.00,  9998.00, now()),
    ('f0000000-0000-4000-8000-000000000002', 'd0000000-0000-4000-8000-000000000001',
     'PRD-1002', 'Wireless Ergonomic Mouse',     1,  1499.00,  1499.00, now()),

    -- Order 2 -> 8999.00*3 = 26997.00
    ('f0000000-0000-4000-8000-000000000003', 'd0000000-0000-4000-8000-000000000002',
     'PRD-1003', 'Noise Cancelling Headphones',  3,  8999.00, 26997.00, now()),

    -- Order 3 -> 27999.00*1 = 27999.00
    ('f0000000-0000-4000-8000-000000000004', 'd0000000-0000-4000-8000-000000000003',
     'PRD-1004', '27-inch 4K IPS Monitor',       1, 27999.00, 27999.00, now())
ON CONFLICT (id) DO NOTHING;

COMMIT;

-- ---------------------------------------------------------------------------
-- Verify
-- ---------------------------------------------------------------------------
-- Totals must reconcile — this should return zero rows:
-- SELECT o.order_number, o.total_amount, SUM(oi.total_price) AS items_total
-- FROM orders o JOIN order_items oi ON oi.order_id = o.id
-- GROUP BY o.order_number, o.total_amount
-- HAVING o.total_amount <> SUM(oi.total_price);

-- SELECT o.order_number, o.status, o.total_amount, o.currency,
--        oi.product_id, oi.quantity, oi.unit_price
-- FROM orders o JOIN order_items oi ON oi.order_id = o.id
-- ORDER BY o.order_number;
