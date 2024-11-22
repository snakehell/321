alter table if exists route_nodes
    add column if not exists sikn_number integer;

alter table if exists route_nodes_aud
    add column if not exists sikn_number integer;
