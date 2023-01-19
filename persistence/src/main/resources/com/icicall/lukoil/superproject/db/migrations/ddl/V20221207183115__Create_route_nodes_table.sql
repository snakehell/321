create table if not exists route_nodes (
    id              uuid    not null,
    code            varchar not null,
    name            varchar not null,
    knote           varchar,
    railway_name    varchar,
    active          boolean not null,

    constraint route_nodes_pk primary key (id),
    constraint route_nodes_uq unique (code)
);

create table if not exists route_nodes_aud (
    id              uuid    not null,
    rev             integer not null,
    revtype         smallint,
    code            varchar,
    name            varchar,
    knote           varchar,
    railway_name    varchar,
    active          boolean,

    constraint route_nodes_aud_pk primary key (id, rev),
    constraint route_nodes_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
