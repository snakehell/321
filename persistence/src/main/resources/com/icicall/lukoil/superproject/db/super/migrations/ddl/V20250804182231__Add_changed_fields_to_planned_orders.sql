alter table if exists planned_orders
    add column if not exists changed_outgoing_number varchar,
    add column if not exists planned_order_changed_date date;

alter table if exists planned_orders_aud
    add column if not exists changed_outgoing_number varchar,
    add column if not exists planned_order_changed_date date;
