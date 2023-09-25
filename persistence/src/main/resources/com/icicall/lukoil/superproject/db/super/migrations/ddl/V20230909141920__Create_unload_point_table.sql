create table if not exists unload_points (
    id                 uuid    not null,
    destination        varchar not null,

    constraint unload_point_pk primary key (id),
    constraint unload_point_uq unique (destination)
);
