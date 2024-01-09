alter table if exists transshipment_acts
    add column if not exists document_value numeric(16, 3);

alter table if exists transshipment_acts_aud
    add column if not exists document_value numeric(16, 3);
