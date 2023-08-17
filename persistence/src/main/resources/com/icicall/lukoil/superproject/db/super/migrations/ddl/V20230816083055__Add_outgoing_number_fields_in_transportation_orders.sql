alter table if exists transportation_orders
    add column if not exists outgoing_month_number integer,
    add column if not exists outgoing_number_full varchar;

alter table if exists transportation_orders_aud
    add column if not exists outgoing_month_number integer,
    add column if not exists outgoing_number_full varchar;
