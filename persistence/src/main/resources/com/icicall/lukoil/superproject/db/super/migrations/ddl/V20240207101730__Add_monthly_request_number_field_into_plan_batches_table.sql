alter table if exists plan_batches
    add column if not exists monthly_request_number varchar;

alter table if exists plan_batches_aud
    add column if not exists monthly_request_number varchar;
