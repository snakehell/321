alter table if exists plan_batches
    add column if not exists approval_status varchar,
    add column if not exists approval_status_timestamp timestamp;

alter table if exists plan_batches_aud
    add column if not exists approval_status varchar,
    add column if not exists approval_status_timestamp timestamp;
