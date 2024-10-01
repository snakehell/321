alter table if exists plan_batches
    drop column if exists schedule_owner_name;

alter table if exists plan_batches_aud
    drop column if exists schedule_owner_name;

alter table if exists transportation_orders
    drop column if exists schedule_owner_name;

alter table if exists transportation_orders_aud
    drop column if exists schedule_owner_name;
