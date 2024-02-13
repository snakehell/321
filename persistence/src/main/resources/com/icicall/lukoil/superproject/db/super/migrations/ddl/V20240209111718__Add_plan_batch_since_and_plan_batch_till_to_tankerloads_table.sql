alter table if exists tankerloads
    add column if not exists plan_batch_since date,
    add column if not exists plan_batch_till date,
    add column if not exists transferring boolean default false;

alter table if exists tankerloads_aud
    add column if not exists plan_batch_since date,
    add column if not exists plan_batch_till date,
    add column if not exists transferring boolean;
