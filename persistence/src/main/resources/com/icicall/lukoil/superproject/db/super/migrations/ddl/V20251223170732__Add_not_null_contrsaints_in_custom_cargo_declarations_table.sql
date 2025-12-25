alter table if exists custom_cargo_declarations
    alter column type_id set not null,
    alter column consignor_id set not null,
    alter column registration_date set not null;

alter table if exists custom_cargo_declaration_positions
    alter column gross_weight set not null,
    alter column net_weight set not null;
