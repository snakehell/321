create table if not exists tn_route_telegram_correction_documents (
    id              uuid    not null,
    number          varchar,
    create_date     varchar,
    document_text   varchar,

    constraint tn_route_telegram_correction_documents_pk primary key (id)
);
