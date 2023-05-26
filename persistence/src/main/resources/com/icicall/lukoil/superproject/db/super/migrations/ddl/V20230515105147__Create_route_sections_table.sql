create table if not exists route_sections (
    id                uuid    not null,
    ordinal           integer not null,
    tariff_section_id uuid    not null,
    route_id          uuid    not null,

    constraint route_sections_pk primary key (id),
    constraint route_sections_tariff_section_id_fk foreign key (tariff_section_id) references tariff_sections (id),
    constraint route_sections_route_id_fk foreign key (route_id) references routes (id)
);

create table if not exists route_sections_aud (
    id                uuid    not null,
    rev               integer not null,
    revtype           smallint,
    ordinal           integer,
    tariff_section_id uuid,
    route_id          uuid,

    constraint route_sections_aud_pk primary key (id, rev),
    constraint route_sections_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
