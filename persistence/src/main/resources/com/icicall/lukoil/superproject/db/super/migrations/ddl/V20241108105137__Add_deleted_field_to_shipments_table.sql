alter table if exists shipments
    add column if not exists deleted boolean not null default false;

alter table if exists shipments_aud
    add column if not exists deleted boolean;
