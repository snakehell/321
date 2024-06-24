create table if not exists shipping_document_events
(
    id                              uuid      not null,
    shipping_document_external_code varchar   not null,
    shipping_document_order_number  varchar,
    data_type                       varchar   not null,
    event_type                      varchar   not null,
    event_status                    varchar   not null,
    created_timestamp               timestamp not null,

    constraint shipping_document_events_pk primary key (id)
);
