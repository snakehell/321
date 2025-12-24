alter table oil_density_mass_conversion_tables
    add column if not exists rounding_mode varchar;
