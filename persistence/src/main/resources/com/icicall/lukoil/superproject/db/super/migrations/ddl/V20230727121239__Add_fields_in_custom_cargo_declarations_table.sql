alter table if exists custom_cargo_declarations
    add column if not exists type_id                         uuid,
    add column if not exists producer_id                     uuid,
    add column if not exists registration_date               date,
    add column if not exists temporary_custom_declaration_id uuid;

alter table custom_cargo_declarations
    add constraint custom_cargo_declarations_type_id_fk foreign key (type_id) references custom_declaration_types (id),
    add constraint custom_cargo_declarations_producer_id_fk foreign key (producer_id) references counterparties (id),
    add constraint custom_cargo_declarations_temporary_custom_declaration_id_fk foreign key (temporary_custom_declaration_id) references custom_cargo_declarations (id);

alter table if exists custom_cargo_declarations_aud
    add column if not exists type_id                         uuid,
    add column if not exists producer_id                     uuid,
    add column if not exists registration_date               date,
    add column if not exists temporary_custom_declaration_id uuid;

alter table if exists custom_cargo_declaration_positions
    add column if not exists gross_weight numeric(13, 3),
    add column if not exists net_weight   numeric(13, 3);

alter table custom_cargo_declaration_positions_aud
    add column if not exists gross_weight numeric(13, 3),
    add column if not exists net_weight   numeric(13, 3);
