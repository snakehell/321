alter table if exists plan_batches
    add column if not exists export_schedule_change_date   date,
    add column if not exists export_schedule_change_number varchar;

alter table if exists plan_batches_aud
    add column if not exists export_schedule_change_date   date,
    add column if not exists export_schedule_change_number varchar;

alter table if exists transportation_orders
    add column if not exists export_schedule_change_date   date,
    add column if not exists export_schedule_change_number varchar;

alter table if exists transportation_orders_aud
    add column if not exists export_schedule_change_date   date,
    add column if not exists export_schedule_change_number varchar;
