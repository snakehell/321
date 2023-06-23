create table if not exists upload_document_events (
    id              uuid    not null,
    file_name       varchar not null,
    content_type    varchar,
    size            bigint,
    description     varchar,
    data_type       varchar not null,
    status          varchar not null,
    created_timestamp       timestamp   not null,
    upload_username         varchar,
    upload_timestamp        timestamp,
    processed_username     varchar,
    processed_timestamp    timestamp,
    upload_document_header_id   uuid,

    constraint upload_document_headers_pk primary key (id)
);
