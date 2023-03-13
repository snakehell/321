create table if not exists tn_tariff_catalog_items (
    id          uuid    not null,
    TARIFFID    varchar,
    BEGDATE     varchar,
    TARIFFNAME  varchar,
    TARIFFVAL   varchar,
    TARIFFCODE  varchar,
    AOMNID      varchar,
    AOMNNAME    varchar,
    TARUNITCOD  varchar,
    CURRENCYID  varchar,
    CURRENCY    varchar,
    ISCHANGE    varchar,
    TARIFFNAM2  varchar,

    constraint tn_tariff_catalog_items_pk primary key (id)
);
