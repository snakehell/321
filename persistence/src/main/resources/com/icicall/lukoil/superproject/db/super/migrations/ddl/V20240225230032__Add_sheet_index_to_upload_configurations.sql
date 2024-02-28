alter table if exists upload_configurations add column if not exists sheet_index integer;

alter table if exists upload_configurations_aud add column if not exists sheet_index integer;
