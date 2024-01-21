alter table if exists transshipment_act_positions
    add column if not exists customs_cargo_declaration varchar;

alter table if exists transshipment_act_positions_aud
    add column if not exists customs_cargo_declaration varchar;
