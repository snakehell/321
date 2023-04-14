create table if not exists currencies (
    id        uuid    not null,
    name      varchar not null,
    full_name varchar,
    code      varchar,

    constraint currencies_pk primary key (id)
);
