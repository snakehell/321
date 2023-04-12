alter table if exists shipments
    add column if not exists order_number_lukoil varchar(255);
