alter table if exists routes
    add column if not exists last_change_timestamp timestamp;

alter table if exists routes_aud
    add column if not exists last_change_timestamp timestamp;
