create table if not exists upload_document_headers (
    id              uuid    not null,
    file_name       varchar not null,
    content_type    varchar,
    description     varchar,
    source          varchar,
    username        varchar,
    created_date    timestamp   not null,

    constraint upload_document_headers_pk primary key (id)
);

create table if not exists upload_documents (
    id          uuid         not null,
    header_id   uuid         not null,
    content     bytea,

    constraint upload_documents_pk primary key (id),
    constraint upload_documents_header_id_fk
        foreign key (header_id) references upload_document_headers on delete cascade
);
