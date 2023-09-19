create table if not exists oil_density_mass_conversion_tables (
    id   uuid    not null,
    name varchar not null,
    code varchar not null,

    constraint oil_density_mass_conversion_tables_pk primary key (id)
)
