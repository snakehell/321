create table if not exists integration_requests (
    id              uuid        not null,
    timestamp       timestamp   not null,
    username        varchar,
    system_sender   varchar,
    system_receiver varchar,
    data_flow       varchar     not null,
    type            varchar     not null,

    constraint integration_requests_pk primary key (id)
);

create table if not exists integration_request_entities (
    integration_request_id      uuid    not null,
    entity_id                   varchar not null,
    entity_integration_version  timestamp,

    constraint integration_request_entities_pk primary key (integration_request_id, entity_id)
);

create table if not exists integration_request_bodies (
    id                      uuid    not null,
    integration_request_id  uuid    not null,
    serialized_body         varchar,

    constraint integration_request_bodies_pk primary key (id)
);

create table if not exists integration_request_statuses (
    id                      uuid    not null,
    timestamp               timestamp   not null,
    integration_request_id  uuid    not null,
    status                  varchar not null,
    message                 varchar,

    constraint integration_request_statuses_pk primary key (id)
);
