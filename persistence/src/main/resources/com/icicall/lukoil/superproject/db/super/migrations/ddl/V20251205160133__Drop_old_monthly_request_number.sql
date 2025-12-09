alter table if exists plan_batches
    drop column if exists monthly_request_number;

alter table if exists plan_batches_aud
    drop column if exists monthly_request_number;

alter table if exists transportation_orders
    drop column if exists monthly_request_number;

alter table if exists transportation_orders_aud
    drop column if exists monthly_request_number;
