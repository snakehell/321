create table if not exists business_operations (
    id          uuid    not null,
    code        varchar not null,
    name        varchar not null,
    description varchar,

    constraint business_operations_pk primary key (id),
    constraint business_operations_uq unique (code)
);

create table if not exists business_operations_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    code        varchar,
    name        varchar,
    description varchar,

    constraint business_operations_aud_pk primary key (id, rev),
    constraint business_operations_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
