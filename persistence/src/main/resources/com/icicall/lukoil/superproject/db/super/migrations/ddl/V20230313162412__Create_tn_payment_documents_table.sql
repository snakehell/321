create table if not exists tn_payment_assignment_documents (
    id          uuid    not null,
    ORDERID     varchar,
    TYPEDOCID   varchar,
    DOCUMENT    varchar,
    CREADATE    varchar,
    MODIDATE    varchar,
    ZPCODE      varchar,
    ZPPAYNUM    varchar,
    ZPORDNUM    varchar,

    constraint tn_payment_assignment_documents_pk primary key (id)
);
