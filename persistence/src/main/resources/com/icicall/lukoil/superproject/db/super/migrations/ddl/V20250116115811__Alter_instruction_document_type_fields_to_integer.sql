alter table if exists loading_instruction_documents
    alter column originals_number type integer using originals_number::integer,
    alter column copies_number type integer using copies_number::integer;

alter table if exists loading_instruction_documents_aud
    alter column originals_number type integer using originals_number::integer,
    alter column copies_number type integer using copies_number::integer;

alter table if exists loading_instruction_document_types
    alter column default_copies_number drop default,
    alter column default_copies_number type integer using default_copies_number::integer,
    alter column default_originals_number drop default,
    alter column default_originals_number type integer using default_originals_number::integer;

alter table if exists loading_instruction_document_types_aud
    alter column default_copies_number type integer using default_copies_number::integer,
    alter column default_originals_number type integer using default_originals_number::integer;
