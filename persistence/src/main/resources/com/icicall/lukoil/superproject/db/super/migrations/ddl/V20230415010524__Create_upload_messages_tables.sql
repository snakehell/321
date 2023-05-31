create table if not exists upload_messages (
    id              uuid    not null,
    message_id      varchar not null,
    from_sender     varchar,
    sent_timestamp  timestamp,
    received_timestamp  timestamp,
    upload_timestamp    timestamp,
    subject         varchar,
    content_type    varchar,
    size            integer,
    status          varchar not null,
    created_timestamp   timestamp   not null,

    constraint upload_messages_pk primary key (id)
);

create table if not exists upload_message_attachments (
    id                  uuid    not null,
    upload_message_id   uuid    not null,
    file_name           varchar not null,
    content_type        varchar,
    size                integer,
    upload_document_header_id   uuid,
    created_timestamp   timestamp   not null,

    constraint upload_message_attachments_pk primary key (id),
    constraint upload_message_attachments_upload_message_id_fk
        foreign key (upload_message_id) references upload_messages(id)
);
