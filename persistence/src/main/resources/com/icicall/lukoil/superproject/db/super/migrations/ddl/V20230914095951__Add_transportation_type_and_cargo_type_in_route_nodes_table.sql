alter table if exists route_nodes
    add column if not exists transportation_type varchar,
    add column if not exists cargo_type          varchar;

alter table if exists route_nodes_aud
    add column if not exists transportation_type varchar,
    add column if not exists cargo_type          varchar;
