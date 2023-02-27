create table if not exists message_entities (
    message_id  uuid    not null,
    entity_id   varchar not null,

    constraint message_entities_pk primary key (message_id, entity_id)
);
