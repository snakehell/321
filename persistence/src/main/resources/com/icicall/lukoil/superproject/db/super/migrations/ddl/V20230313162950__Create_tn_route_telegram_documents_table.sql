create table if not exists tn_route_telegram_documents (
    id          uuid    not null,
    ORDERID     varchar,
    TYPEDOCID   varchar,
    TYPEDOC     varchar,
    DOCUMENT    varchar,
    CREADATE    varchar,
    MODIDATE    varchar,

    constraint tn_route_telegram_documents_pk primary key (id)
);
