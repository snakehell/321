alter table if exists custom_cargo_declaration_positions
    add column if not exists temporary_custom_declaration_id uuid;

alter table if exists custom_cargo_declaration_positions
    add constraint custom_cargo_declaration_positions_temporary_ccd_id_fk
        foreign key (temporary_custom_declaration_id) references custom_cargo_declarations (id);

alter table if exists custom_cargo_declaration_positions_aud
    add column if not exists temporary_custom_declaration_id uuid;
