alter table if exists routes
    add column if not exists code varchar;

alter table if exists routes
    add constraint routes_uq unique (code);

alter table if exists routes_aud
    add column if not exists code varchar;
