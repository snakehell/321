alter table if exists custom_declaration_types
    add column if not exists term_type varchar;

alter table if exists custom_declaration_types_aud
    add column if not exists term_type varchar;
