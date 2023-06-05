create table if not exists service_types (
    id               uuid       not null,
    code             varchar    not null,
    name             varchar    not null,

    constraint service_types_pk primary key (id),
    constraint service_types_uq unique (code)
);
