create table if not exists route_sections (
    id                uuid not null,
    ordinal           integer,
    tariff_section_id uuid not null,
    route_id          uuid not null,

    constraint route_sections_pk primary key (id),
    constraint route_sections_tariff_section_id_fk foreign key (tariff_section_id) references tariff_sections (id),
    constraint route_sections_route_id_fk foreign key (route_id) references routes (id)
);
