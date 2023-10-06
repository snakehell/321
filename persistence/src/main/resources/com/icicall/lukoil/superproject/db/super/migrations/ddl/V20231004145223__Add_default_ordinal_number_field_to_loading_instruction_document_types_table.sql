alter table if exists loading_instruction_document_types
    add column if not exists default_ordinal_number smallint;

alter table if exists loading_instruction_document_types_aud
    add column if not exists default_ordinal_number smallint;
