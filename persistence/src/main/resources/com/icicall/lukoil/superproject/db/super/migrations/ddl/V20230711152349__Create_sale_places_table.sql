create table if not exists sales_places (
    id            uuid    not null,
    code          varchar not null,
    name          varchar not null,
    full_name     varchar,
    english_name  varchar,
    external_code varchar,
    country_id    uuid,
    active        boolean default true,

    constraint sales_places_pk primary key (id),
    constraint sales_places_uq unique (code),
    constraint sales_places_country_id_fk foreign key (country_id) references countries (id)
);

create table if not exists sales_places_aud (
    id            uuid    not null,
    rev           integer not null,
    revtype       smallint,
    code          varchar,
    name          varchar,
    full_name     varchar,
    english_name  varchar,
    external_code varchar,
    country_id    uuid,
    active        boolean default true,

    constraint sales_places_aud_pk primary key (id, rev),
    constraint sales_places_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
