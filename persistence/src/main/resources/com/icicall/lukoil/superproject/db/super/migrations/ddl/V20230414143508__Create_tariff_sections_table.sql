create table if not exists tariff_sections (
    id                  uuid    not null,
    name                varchar not null,
    code                varchar not null,
    service_provider_id uuid,
    cargo_type          varchar not null,
    length              decimal(19, 3),
    active              boolean default true,

    constraint tariff_sections_pk primary key (id),
    constraint tariff_sections_uq unique (code),
    constraint tariff_sections_service_provider_id_fk foreign key (service_provider_id) references counterparties (id)
);

create table if not exists tariff_sections_aud (
    id                  uuid    not null,
    rev                 integer not null,
    revtype             smallint,
    name                varchar,
    code                varchar,
    service_provider_id uuid,
    cargo_type          varchar,
    length              decimal(19, 3),
    active              boolean,

    constraint tariff_sections_aud_pk primary key (id, rev),
    constraint tariff_sections_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
