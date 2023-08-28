alter table if exists payment_documents
    add column if not exists document_field varchar;

alter table if exists payment_documents_aud
    add column if not exists document_field varchar;
