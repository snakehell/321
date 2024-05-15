alter table if exists transshipment_acts
    add column if not exists additional_documents_version timestamp;

alter table if exists transshipment_acts_aud
    add column if not exists additional_documents_version timestamp;
