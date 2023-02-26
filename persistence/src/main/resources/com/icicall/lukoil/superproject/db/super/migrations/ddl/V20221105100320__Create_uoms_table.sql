create table if not exists uoms (
    id      uuid    not null,
    code    varchar not null,
    name    varchar not null,

    constraint uoms_pk primary key (id),
    constraint uoms_uq unique (code)
);
