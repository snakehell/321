create table if not exists subsoil_tracts (
    id   uuid    not null,
    name varchar not null,
    code integer not null,

    constraint subsoil_tracts_pk primary key (id),
    constraint subsoil_tracts_uq unique (code)
);

create table if not exists subsoil_tracts_aud (
    id      uuid    not null,
    rev     integer not null,
    revtype smallint,
    name    varchar,
    code    integer,

    constraint subsoil_tracts_aud_pk primary key (id, rev),
    constraint subsoil_tracts_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
