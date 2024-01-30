alter table if exists tankerloads
    add column if not exists deleted boolean not null default false;

alter table if exists tankerloads_aud
    add column if not exists deleted boolean;
