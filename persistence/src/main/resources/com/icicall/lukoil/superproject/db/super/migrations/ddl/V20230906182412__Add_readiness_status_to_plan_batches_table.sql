alter table if exists plan_batches
    add column if not exists readiness_status varchar not null default 'DRAFT';

alter table if exists plan_batches_aud
    add column if not exists readiness_status varchar;
