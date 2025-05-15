alter table if exists transportation_orders
    add column if not exists closure_quantity numeric(16, 3);

alter table if exists transportation_orders_aud
    add column if not exists closure_quantity numeric(16, 3);
