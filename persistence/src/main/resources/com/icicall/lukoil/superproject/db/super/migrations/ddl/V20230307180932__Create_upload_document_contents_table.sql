create table if not exists upload_document_contents (
    id                          uuid    not null,
    type                        varchar not null,
    upload_document_event_id    uuid    not null,
    line_number                 integer,
    processing_status           varchar,
    processing_timestamp        timestamp,
    processing_description      varchar,

    constraint upload_document_contents_pk primary key (id),
    constraint upload_document_contents_upload_document_event_id_fk
        foreign key (upload_document_event_id) references upload_document_events (id)
);
