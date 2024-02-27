alter table if exists transportation_orders add column if not exists confirmation_change_number integer not null default 0;

alter table if exists transportation_orders_aud add column if not exists confirmation_change_number integer;
