alter table if exists planned_order_settings
    add column if not exists sort_number integer;

alter table if exists planned_order_settings_aud
    add column if not exists sort_number integer;

alter table if exists planned_orders
    add column if not exists appendix_number integer;

alter table if exists planned_orders_aud
    add column if not exists appendix_number integer;

alter table if exists planned_orders
    alter column consignor_id drop not null;

alter table if exists planned_orders
    drop column comment;

alter table if exists planned_orders_aud
    drop column comment;

alter table if exists setting_sales_places
    drop column comment;

alter table if exists setting_sales_places_aud
    drop column comment;
