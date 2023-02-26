create table if not exists message_bodies (
    id              uuid    not null,
    message_id      uuid    not null,
    serialized_body varchar,

    constraint message_bodies_pk primary key (id)
);
