alter table if exists transportation_orders
    rename column ccd to ccd_temporary;

alter table if exists transportation_orders_aud
    rename column ccd to ccd_temporary;
