alter table if exists transportation_orders
    add column if not exists producer_name          varchar,
    add column if not exists consignor_name         varchar,
    add column if not exists tariff_payer_name      varchar,
    add column if not exists exporter_name          varchar,
    add column if not exists schedule_owner_name    varchar;

alter table if exists transportation_orders_aud
    add column if not exists producer_name          varchar,
    add column if not exists consignor_name         varchar,
    add column if not exists tariff_payer_name      varchar,
    add column if not exists exporter_name          varchar,
    add column if not exists schedule_owner_name    varchar;
