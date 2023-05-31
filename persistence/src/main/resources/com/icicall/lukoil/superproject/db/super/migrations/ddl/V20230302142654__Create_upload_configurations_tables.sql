create table if not exists upload_configurations (
    id          uuid    not null,
    name        varchar not null,
    data_type   varchar not null,

    constraint upload_configurations_pk primary key (id)
);

create table if not exists upload_configurations_aud (
    id          uuid not null,
    rev         integer not null,
    revtype     smallint,
    name        varchar,
    data_type   varchar,

    constraint upload_configurations_aud_pk primary key (id, rev),
    constraint upload_configurations_aud_rev_fk foreign key (rev) references custom_revinfo
);

create table if not exists upload_configuration_values (
    id                      uuid    not null,
    key                     varchar not null,
    value                   varchar not null,
    upload_configuration_id uuid    not null,

    constraint upload_configuration_values_pk primary key (id),
    constraint upload_configuration_values_upload_configuration_id_fk
        foreign key (upload_configuration_id) references upload_configurations on delete cascade
);

create table if not exists upload_configuration_values_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    key                     varchar,
    value                   varchar,
    upload_configuration_id uuid,

    constraint upload_configuration_values_aud_pk primary key (id, rev),
    constraint upload_configuration_values_aud_rev_fk foreign key (rev) references custom_revinfo
);
