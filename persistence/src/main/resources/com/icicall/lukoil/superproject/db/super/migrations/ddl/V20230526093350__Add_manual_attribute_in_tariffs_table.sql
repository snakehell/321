alter table if exists tariffs
    add column if not exists manually boolean not null default false;

alter table if exists tariffs_aud
    add column if not exists manually boolean;
