alter table if exists transportation_orders
    add column if not exists schedule_owner_name varchar;

alter table if exists transportation_orders_aud
    add column if not exists schedule_owner_name varchar;
