alter table if exists cargo_flows
    add column if not exists cargo_type varchar;

alter table if exists cargo_flows_aud
    add column if not exists cargo_type varchar;
