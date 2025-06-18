create table if not exists upload_document_notifications (
    id                          uuid        not null,
    upload_document_event_id    uuid        not null,
    timestamp                   timestamp   not null,
    notify_type                 varchar     not null,
    skipped                     boolean     not null    default false,
    serialized_details          varchar,
    created_timestamp           timestamp,

    constraint upload_document_notifications_pk primary key (id)
);
