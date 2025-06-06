alter table if exists tankerloads
    rename column loading_date to shipping_date;

alter table if exists tankerloads_aud
    rename column loading_date to shipping_date;
