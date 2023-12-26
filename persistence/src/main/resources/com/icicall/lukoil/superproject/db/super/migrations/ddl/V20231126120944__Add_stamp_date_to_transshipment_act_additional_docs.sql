alter table if exists transshipment_act_additional_docs
    add column if not exists stamp_date date;

alter table if exists transshipment_act_additional_docs_aud
    add column if not exists stamp_date date;
