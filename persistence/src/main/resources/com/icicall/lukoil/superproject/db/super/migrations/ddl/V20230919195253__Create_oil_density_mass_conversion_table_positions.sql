create table if not exists oil_density_mass_conversion_table_positions (
    id                                   uuid           not null,
    oil_density_mass_conversion_table_id uuid           not null,
    density_20                           numeric(19, 1) not null,
    density_15                           numeric(19, 2),
    oil_density_at_degree_api            numeric(19, 2) not null,
    kbbl                                 numeric(19, 4) not null,

    constraint oil_density_mass_conversion_table_positions_pk primary key (id),
    constraint oil_density_mass_conversion_table_positions_fk foreign key (oil_density_mass_conversion_table_id)
        references oil_density_mass_conversion_tables (id)
)
