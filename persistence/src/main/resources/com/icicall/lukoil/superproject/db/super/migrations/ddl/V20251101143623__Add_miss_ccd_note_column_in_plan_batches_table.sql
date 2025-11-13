alter table if exists plan_batches
    add column if not exists miss_ccd_note varchar;

alter table if exists plan_batches_aud
    add column if not exists miss_ccd_note varchar;
