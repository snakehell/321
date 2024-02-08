alter table if exists upload_configuration_values
    add column if not exists placement              varchar,
    add column if not exists search_binding         varchar,
    add column if not exists required               boolean not null default true,
    add column if not exists regexp                 varchar,
    add column if not exists regexp_capturing_group integer,
    add column if not exists formats                varchar;

alter table if exists upload_configuration_values_aud
    add column if not exists placement              varchar,
    add column if not exists search_binding         varchar,
    add column if not exists required               boolean not null default true,
    add column if not exists regexp                 varchar,
    add column if not exists regexp_capturing_group integer,
    add column if not exists formats                varchar;
