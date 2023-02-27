create table if not exists responses (
    message_id        uuid        not null,
    message_timestamp   timestamp   not null,
    system_sender       varchar     not null,
    system_receiver     varchar     not null,
    entity_id           varchar     not null,
    status              integer     not null,
    external_code       varchar,
    serialized_messages varchar,

    constraint responses_pk primary key (message_id, message_timestamp, system_sender, entity_id)
);
