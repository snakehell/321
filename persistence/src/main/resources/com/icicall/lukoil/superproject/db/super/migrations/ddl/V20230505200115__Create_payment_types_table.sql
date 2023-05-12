create table if not exists payment_types (
    id               uuid       not null,
    code             varchar    not null,
    name             varchar    not null,

    constraint payment_types_pk primary key (id),
    constraint payment_types_uq unique (code)
);
