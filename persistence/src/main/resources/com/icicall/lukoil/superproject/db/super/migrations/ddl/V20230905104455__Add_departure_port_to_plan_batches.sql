alter table if exists plan_batches
    add column if not exists departure_port_id uuid;

alter table if exists plan_batches
    add constraint plan_batches_departure_port_id_fk
    foreign key (departure_port_id) references route_nodes (id);

alter table if exists plan_batches_aud
    add column if not exists departure_port_id uuid;
