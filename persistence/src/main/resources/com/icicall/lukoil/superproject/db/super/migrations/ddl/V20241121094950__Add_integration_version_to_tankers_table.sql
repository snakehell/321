alter table if exists tankers
    add column if not exists integration_version timestamp not null default current_timestamp;

alter table if exists tankers_aud
    add column if not exists integration_version timestamp;
