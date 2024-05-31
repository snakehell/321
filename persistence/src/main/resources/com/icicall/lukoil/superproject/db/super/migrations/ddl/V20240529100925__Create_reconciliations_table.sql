create table if not exists reconciliations (
    id                  uuid        not null,
    created_timestamp   timestamp   not null,
    date                date        not null,
    suspended           boolean     not null default false,

    constraint reconciliations_pk primary key (id)
);
