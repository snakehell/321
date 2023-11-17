alter table if exists tankers
    add column if not exists draft boolean not null default false;

alter table if exists tankers_aud
    add column if not exists draft boolean;
