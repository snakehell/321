alter table if exists transshipment_acts
    drop column if exists customs_cargo_declaration;

alter table if exists transshipment_acts_aud
    drop column if exists customs_cargo_declaration;
