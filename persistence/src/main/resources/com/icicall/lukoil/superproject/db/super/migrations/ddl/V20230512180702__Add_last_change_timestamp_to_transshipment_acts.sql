alter table if exists transshipment_acts
    add column if not exists last_change_timestamp timestamp;

alter table if exists transshipment_acts_aud
    add column if not exists last_change_timestamp timestamp;
