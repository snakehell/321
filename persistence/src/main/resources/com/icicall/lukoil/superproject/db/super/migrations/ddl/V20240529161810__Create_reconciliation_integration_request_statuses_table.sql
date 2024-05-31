create table if not exists reconciliation_integration_request_statuses (
    id                      uuid        not null,
    timestamp               timestamp   not null,
    integration_request_id  uuid        not null,
    entity_id               varchar     not null,
    answered_entity_id      varchar,
    answered_timestamp      timestamp,
    external_code           varchar,
    status                  varchar     not null,
    message                 varchar,

    constraint reconciliation_integration_request_statuses_pk primary key (id)
);
