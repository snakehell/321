create table if not exists material_technical_resource_classes (
    id          uuid    not null,
    code        varchar not null,
    name        varchar not null,
    level       integer not null,
    parent_code varchar,
    sip         varchar,
    comment     varchar,

    constraint material_technical_resource_classes_pk primary key (id),
    constraint material_technical_resource_classes_uq unique (code)
);

create table if not exists material_technical_resource_classes_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    code        varchar,
    name        varchar,
    level       integer,
    parent_code varchar,
    sip         varchar,
    comment     varchar,

    constraint material_technical_resource_classes_aud_pk primary key (id, rev),
    constraint material_technical_resource_classes_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
