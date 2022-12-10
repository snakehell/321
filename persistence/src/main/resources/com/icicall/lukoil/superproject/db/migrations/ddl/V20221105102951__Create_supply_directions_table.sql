create table if not exists supply_directions (
    id              uuid    not null,
    code            varchar not null,
    name            varchar not null,
    english_name    varchar,
    active          boolean not null,

    constraint supply_directions_pk primary key (id),
    constraint supply_directions_uq unique (code)
);

create table if not exists supply_directions_aud (
    id              uuid    not null,
    rev             integer not null,
    revtype         smallint,
    code            varchar,
    name            varchar,
    english_name    varchar,
    active          boolean,

    constraint supply_directions_aud_pk primary key (id, rev),
    constraint supply_directions_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
