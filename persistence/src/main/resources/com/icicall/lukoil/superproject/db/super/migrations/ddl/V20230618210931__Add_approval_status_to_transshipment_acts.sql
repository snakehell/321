alter table if exists transshipment_acts
    add column if not exists approval_status varchar,
    add column if not exists approval_status_timestamp timestamp;

alter table if exists transshipment_acts_aud
    add column if not exists approval_status varchar,
    add column if not exists approval_status_timestamp timestamp;
