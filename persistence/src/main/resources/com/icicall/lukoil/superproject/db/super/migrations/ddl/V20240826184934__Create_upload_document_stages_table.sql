create table if not exists upload_document_stages (
    id                          uuid        not null,
    upload_document_event_id    uuid        not null,
    type                        varchar     not null,
    status                      varchar     not null,
    start_timestamp             timestamp   not null,
    end_timestamp               timestamp,
    description                 varchar,
    serialized_details          varchar,
    created_timestamp           timestamp   not null,
    modified_timestamp          timestamp,

    constraint upload_document_stages_pk primary key (id),
    constraint upload_document_stages_upload_document_event_id_fk
        foreign key (upload_document_event_id) references upload_document_events(id)
);
