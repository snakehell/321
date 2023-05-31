create table if not exists tn_services (
    id          uuid    not null,
    ORDERID     varchar,
    DATEPER     varchar,
    AOMNID      varchar,
    AOMNNAME    varchar,
    AOMNORD     varchar,
    SERVORD     varchar,
    SERVTYPEID  varchar,
    SERVTYPE    varchar,
    INPUT       varchar,
    OUTPUT      varchar,
    LOST        varchar,
    LOSTNORM    varchar,

    constraint tn_services_pk primary key (id)
);
