alter table if exists custom_cargo_declarations
    drop column temporary_custom_declaration_id;

alter table if exists custom_cargo_declarations_aud
    drop column temporary_custom_declaration_id;
