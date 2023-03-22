create table if not exists external_encoding_dictionaries (
    id            uuid not null,
    belonging     varchar not null,
    external_code varchar not null,
    description   varchar not null,
    document_type varchar not null,
    ksss_code     varchar not null,

    constraint external_encoding_dictionaries_pk primary key (id)
);

create table if not exists external_encoding_dictionaries_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    belonging     varchar,
    external_code varchar,
    description   varchar,
    document_type varchar,
    ksss_code     varchar,

    constraint external_encoding_dictionaries_aud_aud_pk primary key (id, rev),
    constraint external_encoding_dictionaries_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
