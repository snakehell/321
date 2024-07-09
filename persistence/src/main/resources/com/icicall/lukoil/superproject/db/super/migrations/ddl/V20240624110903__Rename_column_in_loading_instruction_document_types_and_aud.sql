alter table if exists loading_instruction_document_types
    rename column visible to activity;

alter table if exists loading_instruction_document_types_aud
    rename column visible to activity;
