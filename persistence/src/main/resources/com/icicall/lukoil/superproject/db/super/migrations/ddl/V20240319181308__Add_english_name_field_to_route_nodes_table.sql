alter table if exists route_nodes
    add column if not exists english_name varchar;

alter table if exists route_nodes_aud
    add column if not exists english_name varchar;
