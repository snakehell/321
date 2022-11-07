create table if not exists supply_conditions (
    id          uuid    not null,
    code        varchar not null,
    name        varchar not null,
    description varchar,
    active      boolean not null,

    constraint supply_conditions_pk primary key (id),
    constraint supply_conditions_uq unique (code)
);
