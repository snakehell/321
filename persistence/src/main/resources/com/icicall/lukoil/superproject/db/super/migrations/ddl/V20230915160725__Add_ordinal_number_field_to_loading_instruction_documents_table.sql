alter table if exists loading_instruction_documents
    add column if not exists ordinal_number smallint not null default 0;

alter table if exists loading_instruction_documents_aud
    add column if not exists ordinal_number smallint;
