alter table if exists shipments
    add column if not exists arrival_point_id uuid,
    add column if not exists arrival_date date,
    add column if not exists forwarding_termination_point_id uuid,
    add column if not exists forwarding_termination_date date;

alter table if exists shipments
    add constraint shipments_arrival_point_id_fk
        foreign key (arrival_point_id) references route_nodes (id),
    add constraint shipments_forwarding_termination_point_id_fk
        foreign key (forwarding_termination_point_id) references route_nodes (id);

alter table if exists shipments_aud
    add column if not exists arrival_point_id uuid,
    add column if not exists arrival_date date,
    add column if not exists forwarding_termination_point_id uuid,
    add column if not exists forwarding_termination_date date;
