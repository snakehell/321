create table if not exists tariffs (
    id                uuid not null,
    tariff_section_id uuid not null,
    start_date        date,
    service_type_id   uuid,
    price             numeric(19, 2),
    unit              varchar,
    currency_id       uuid,

    constraint tariffs_pk primary key (id),
    constraint tariffs_uq unique (tariff_section_id, start_date, service_type_id),
    constraint tariffs_tariff_section_id_fk foreign key (tariff_section_id) references tariff_sections (id),
    constraint tariffs_service_type_id_fk foreign key (service_type_id) references material_technical_resources (id),
    constraint tariffs_currency_id_fk foreign key (currency_id) references currencies (id)
);

create table if not exists tariffs_aud (
    id                uuid    not null,
    rev               integer not null,
    revtype           smallint,
    tariff_section_id uuid,
    start_date        date,
    service_type_id   uuid,
    price             numeric(19, 2),
    unit              varchar,
    currency_id       uuid,

    constraint tariffs_aud_pk primary key (id, rev),
    constraint tariffs_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
