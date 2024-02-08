alter table if exists upload_configurations add column if not exists charset varchar;

alter table if exists upload_configurations_aud add column if not exists charset varchar;
