alter table if exists upload_configuration_values
    add column if not exists entity_order varchar;

alter table if exists upload_configuration_values_aud
    add column if not exists entity_order varchar;
