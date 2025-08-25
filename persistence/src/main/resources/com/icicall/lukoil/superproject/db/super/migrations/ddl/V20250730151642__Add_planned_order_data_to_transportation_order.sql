alter table if exists transportation_orders
    add column if not exists planned_order_date          date,
    add column if not exists planned_order_number        varchar,
    add column if not exists planned_order_change_number integer;

alter table if exists transportation_orders_aud
    add column if not exists planned_order_date          date,
    add column if not exists planned_order_number        varchar,
    add column if not exists planned_order_change_number integer;
