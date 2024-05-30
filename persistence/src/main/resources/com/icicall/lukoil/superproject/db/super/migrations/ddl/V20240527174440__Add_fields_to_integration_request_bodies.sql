alter table if exists integration_request_bodies
    add column if not exists entity_id varchar,
    add column if not exists entity_integration_version timestamp;
