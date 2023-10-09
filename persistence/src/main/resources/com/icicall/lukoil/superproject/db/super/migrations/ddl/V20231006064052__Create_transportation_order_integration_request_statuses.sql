create table if not exists transportation_order_integration_request_statuses (
    id                      uuid        not null,
    timestamp               timestamp   not null,
    integration_request_id  uuid        not null,
    entity_id               varchar     not null,
    answered_entity_id      varchar,
    external_code           varchar,
    status                  varchar     not null,
    message                 varchar,

    constraint transportation_order_integration_request_statuses_pk primary key (id)
);
