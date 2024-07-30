alter table if exists loading_instructions
    add column if not exists charter_party_date date;

alter table if exists loading_instructions_aud
    add column if not exists charter_party_date date;
