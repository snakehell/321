create table if not exists routes (
    id         uuid    not null,
    name       varchar not null,
    cargo_type varchar not null,
    active     boolean default true,

    constraint routes_fk primary key (id)
);

create table if not exists routes_aud (
    id         uuid    not null,
    rev        integer not null,
    revtype    smallint,
    name       varchar,
    cargo_type varchar,
    active     boolean,

    constraint routes_aud_pk primary key (id, rev),
    constraint routes_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
