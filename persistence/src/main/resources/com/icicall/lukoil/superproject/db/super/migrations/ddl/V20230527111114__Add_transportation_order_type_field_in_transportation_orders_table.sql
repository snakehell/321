alter table if exists transportation_orders
    add column if not exists transportation_order_type varchar;

alter table if exists transportation_orders
    alter column transportation_order_type set not null;

alter table if exists transportation_orders_aud
    add column if not exists transportation_order_type varchar;
