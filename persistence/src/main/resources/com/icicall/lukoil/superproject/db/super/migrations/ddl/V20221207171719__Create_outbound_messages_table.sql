create table if not exists outbound_messages (
    id                      uuid        not null,
    timestamp               timestamp   not null,
    system_sender           varchar     not null,
    system_receiver         varchar     not null,
    data_flow               varchar     not null,

    constraint outbound_messages_pk primary key (id)
);
