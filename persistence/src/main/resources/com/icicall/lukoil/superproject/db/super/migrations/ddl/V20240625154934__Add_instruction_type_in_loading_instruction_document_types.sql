alter table if exists loading_instruction_document_types
    add column if not exists instruction_type varchar;

alter table if exists loading_instruction_document_types_aud
    add column if not exists instruction_type varchar;
