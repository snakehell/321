alter table if exists plan_batches
    drop column if exists approval_status;

alter table if exists plan_batches_aud
    drop column if exists approval_status_timestamp;
