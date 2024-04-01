create table if not exists enlarged_directions(
    id   uuid    not null,
    name varchar not null,

    constraint enlarged_directions_pk primary key (id)
);

create table if not exists enlarged_directions_aud(
    id      uuid    not null,
    rev     integer not null,
    revtype smallint,
    name    varchar,

    constraint enlarged_directions_aud_pk primary key (id, rev),
    constraint enlarged_directions_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
