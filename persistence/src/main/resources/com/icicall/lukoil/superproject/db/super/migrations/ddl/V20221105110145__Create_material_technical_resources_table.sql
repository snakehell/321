create table if not exists material_technical_resources (
    id                  uuid    not null,
    code                varchar not null,
    name                varchar not null,
    full_name           varchar,
    english_name        varchar,
    material_class_code varchar,
    regulatory_document varchar,
    active              boolean not null,

    constraint material_technical_resources_pk primary key (id),
    constraint material_technical_resources_uq unique (code)
);

create table if not exists material_technical_resources_aud (
    id                  uuid    not null,
    rev                 integer not null,
    revtype             smallint,
    code                varchar,
    name                varchar,
    full_name           varchar,
    english_name        varchar,
    material_class_code varchar,
    regulatory_document varchar,
    active              boolean,

    constraint material_technical_resources_aud_pk primary key (id, rev),
    constraint material_technical_resources_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
