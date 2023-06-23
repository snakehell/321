alter table if exists tankers
    add column if not exists last_change_timestamp timestamp default current_timestamp;

alter table if exists tankers_aud
    add column if not exists last_change_timestamp timestamp;
