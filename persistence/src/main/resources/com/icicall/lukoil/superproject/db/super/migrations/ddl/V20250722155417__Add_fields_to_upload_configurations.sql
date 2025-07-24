alter table if exists upload_configurations
    add column if not exists sheet_name varchar,
    add column if not exists include_hidden_sheets boolean default false;

alter table if exists upload_configurations_aud
    add column if not exists sheet_name varchar,
    add column if not exists include_hidden_sheets boolean;
