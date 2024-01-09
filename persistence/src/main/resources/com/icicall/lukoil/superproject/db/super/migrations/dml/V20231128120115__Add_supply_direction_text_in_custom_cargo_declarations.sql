alter table if exists custom_cargo_declarations
    add column if not exists supply_direction_text varchar;

alter table if exists custom_cargo_declarations_aud
    add column if not exists supply_direction_text varchar;
