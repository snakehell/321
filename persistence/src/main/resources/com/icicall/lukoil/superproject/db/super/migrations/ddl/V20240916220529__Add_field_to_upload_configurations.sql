alter table if exists upload_configurations add column if not exists display_name varchar;

alter table if exists upload_configurations_aud add column if not exists display_name varchar;
