create table if not exists tn_tariff_sections (
    id          uuid    not null,
    SUPPLYID    varchar,
    SUPPLYNAME  varchar,
    AOMNID      varchar,
    AOMNNAME    varchar,
    TARIFNUM    varchar,
    TARIFSECID  varchar,
    SECNAME     varchar,
    SERVICEID   varchar,
    SERVNAME    varchar,
    SECLEN      varchar,
    SECLOST     varchar,
    BEGDATE     varchar,

    constraint tn_tariff_sections_pk primary key (id)
);
