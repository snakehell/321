alter table if exists oil_types
    add column if not exists english_name varchar;

alter table if exists oil_types_aud
    add column if not exists english_name varchar;
