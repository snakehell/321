alter table if exists cargo_flows
    add column if not exists active boolean not null default true;

alter table if exists cargo_flows_aud
    add column if not exists active boolean;
