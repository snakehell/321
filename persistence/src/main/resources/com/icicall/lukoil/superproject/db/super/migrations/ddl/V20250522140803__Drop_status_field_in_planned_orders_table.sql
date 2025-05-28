alter table if exists planned_orders
    drop column status;

alter table if exists planned_orders_aud
    drop column status;
