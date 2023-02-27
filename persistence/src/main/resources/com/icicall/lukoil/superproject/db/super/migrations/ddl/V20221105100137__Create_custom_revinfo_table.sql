create table if not exists custom_revinfo (
    id          int     not null,
    timestamp   bigint  not null,
    username    varchar,

    constraint custom_revinfo_pk primary key (id)
);
