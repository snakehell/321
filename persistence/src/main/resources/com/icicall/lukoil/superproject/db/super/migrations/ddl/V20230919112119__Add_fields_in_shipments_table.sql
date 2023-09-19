alter table if exists shipments
    add column if not exists shipment_request_position varchar,
    add column if not exists order_position_lukoil     varchar,
    add column if not exists shipping_date             date,
    add column if not exists system_sender             varchar;

alter table if exists shipments_aud
    add column if not exists shipment_request_position varchar,
    add column if not exists order_position_lukoil     varchar,
    add column if not exists shipping_date             date,
    add column if not exists system_sender             varchar;
