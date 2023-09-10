alter table if exists plan_batches
    add column if not exists integration_version timestamp;

alter table if exists plan_batches_aud
    add column if not exists integration_version timestamp;
