alter table if exists transportation_orders
    add column if not exists compound_type varchar;

alter table if exists transportation_orders_aud
    add column if not exists compound_type varchar;
