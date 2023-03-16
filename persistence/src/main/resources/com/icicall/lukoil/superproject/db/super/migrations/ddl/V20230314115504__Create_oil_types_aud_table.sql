create table if not exists oil_types_aud (
    id                  uuid    not null,
    rev                 integer not null,
    revtype             smallint,
    code                varchar,
    name                varchar,

    constraint oil_types_aud_pk primary key (id, rev),
    constraint oil_types_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
