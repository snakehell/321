create table if not exists subsoil_licences (
    id                           uuid    not null,
    external_id                  integer not null,
    code                         integer not null,
    right_holder_id              uuid,
    historical_right_holder_code integer,
    number                       integer not null,
    series                       varchar not null,
    type_code                    integer not null,
    tract_id                     uuid    not null,
    tract_licence_name           varchar not null,
    start_date                   date    not null,
    end_date                     date    not null,
    addition_end_date            date    not null,
    status                       varchar not null,

    constraint subsoil_licences_pk primary key (id),
    constraint subsoil_licences_right_holder_id_fk foreign key (right_holder_id) references counterparties (id),
    constraint subsoil_licences_tract_id_fk foreign key (tract_id) references subsoil_tracts (id)
);

create table if not exists subsoil_licences_aud (
    id                           uuid    not null,
    rev                          integer not null,
    revtype                      smallint,
    external_id                  integer,
    code                         integer,
    right_holder_id              uuid,
    historical_right_holder_code integer,
    number                       integer,
    series                       varchar,
    type_code                    integer,
    tract_id                     uuid,
    tract_licence_name           varchar,
    start_date                   date,
    end_date                     date,
    addition_end_date            date,
    status                       varchar,

    constraint subsoil_licences_aud_pk primary key (id, rev),
    constraint subsoil_licences_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
