alter table if exists transportation_orders
    add column if not exists route_telegram_external_code varchar;

alter table if exists transportation_orders_aud
    add column if not exists route_telegram_external_code varchar;
