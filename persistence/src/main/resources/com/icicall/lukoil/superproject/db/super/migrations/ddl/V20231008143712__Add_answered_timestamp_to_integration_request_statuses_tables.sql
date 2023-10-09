alter table if exists tanker_integration_request_statuses
    add column if not exists answered_timestamp timestamp;

alter table if exists plan_batch_integration_request_statuses
    add column if not exists answered_timestamp timestamp;

alter table if exists transportation_order_integration_request_statuses
    add column if not exists answered_timestamp timestamp;

alter table if exists transshipment_act_integration_request_statuses
    add column if not exists answered_timestamp timestamp;

alter table if exists inventory_integration_request_statuses
    add column if not exists answered_timestamp timestamp;
