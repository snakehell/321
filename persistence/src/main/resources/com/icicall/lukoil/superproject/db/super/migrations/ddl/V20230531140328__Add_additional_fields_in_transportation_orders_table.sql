alter table if exists transportation_orders
    add column if not exists port_position_number    varchar,
    add column if not exists shipping_date_since     date,
    add column if not exists shipping_date_till      date;


alter table if exists transportation_orders_aud
    add column if not exists port_position_number    varchar,
    add column if not exists shipping_date_since     date,
    add column if not exists shipping_date_till      date;
