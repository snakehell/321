alter table if exists plan_batches
    add column if not exists created_timestamp timestamp;

alter table if exists plan_batches_aud
    add column if not exists created_timestamp timestamp;
