alter table if exists loading_instruction_document_types
    add column if not exists default_copies_number      varchar not null default '6',
    add column if not exists default_originals_number   varchar not null default '1';

alter table if exists loading_instruction_document_types_aud
    add column if not exists default_copies_number      varchar,
    add column if not exists default_originals_number   varchar;
