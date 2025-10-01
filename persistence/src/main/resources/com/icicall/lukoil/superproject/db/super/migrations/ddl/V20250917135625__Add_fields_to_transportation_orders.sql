alter table if exists transportation_orders
    add column if not exists consignee_name     varchar,
    add column if not exists sub_consignee_name varchar;

alter table if exists transportation_orders_aud
    add column if not exists consignee_name     varchar,
    add column if not exists sub_consignee_name varchar;
