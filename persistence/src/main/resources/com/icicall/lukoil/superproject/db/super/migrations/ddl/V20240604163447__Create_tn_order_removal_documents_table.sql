create table if not exists tn_order_removal_documents
(
    id            uuid not null,
    number        varchar,
    document_text varchar,

    constraint tn_order_removal_documents_pk primary key (id)
);
