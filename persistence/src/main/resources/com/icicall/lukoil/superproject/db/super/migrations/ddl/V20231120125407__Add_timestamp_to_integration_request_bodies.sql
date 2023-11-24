alter table if exists integration_request_bodies
    add column if not exists timestamp timestamp default current_timestamp;
