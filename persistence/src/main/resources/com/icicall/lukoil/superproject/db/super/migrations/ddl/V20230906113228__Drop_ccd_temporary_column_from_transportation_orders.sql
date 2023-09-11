alter table if exists transportation_orders
    drop column if exists ccd_temporary;

alter table if exists transportation_orders_aud
    drop column if exists ccd_temporary;
