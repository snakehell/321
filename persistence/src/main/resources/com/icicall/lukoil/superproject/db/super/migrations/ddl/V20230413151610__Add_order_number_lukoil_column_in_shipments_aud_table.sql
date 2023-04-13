alter table if exists shipments_aud
    add column if not exists order_number_lukoil varchar;
