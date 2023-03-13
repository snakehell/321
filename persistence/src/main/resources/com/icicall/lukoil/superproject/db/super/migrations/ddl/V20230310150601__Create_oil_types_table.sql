create table if not exists oil_types (
    id   uuid    not null,
    code varchar not null,
    name varchar not null,

    constraint oil_types_pk primary key (id),
    constraint oil_types_uq unique (code)
);
