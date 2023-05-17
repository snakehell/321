create table if not exists routes (
    id         uuid    not null,
    name       varchar not null,
    cargo_type varchar not null,
    active     boolean default true,

    constraint routes_fk primary key (id)
);
