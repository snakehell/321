alter table if exists plan_batches
    add column if not exists market varchar not null default 'INTERNAL';

alter table if exists plan_batches_aud
    add column if not exists market varchar;
