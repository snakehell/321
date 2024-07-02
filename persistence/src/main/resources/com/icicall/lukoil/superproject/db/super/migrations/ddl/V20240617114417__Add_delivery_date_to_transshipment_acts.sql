alter table if exists transshipment_acts
    add column if not exists delivery_date date;

alter table if exists transshipment_acts_aud
    add column if not exists delivery_date date;
