alter table if exists transportation_orders
    add column if not exists monthly_request_number varchar;

alter table if exists transportation_orders_aud
    add column if not exists monthly_request_number varchar;
