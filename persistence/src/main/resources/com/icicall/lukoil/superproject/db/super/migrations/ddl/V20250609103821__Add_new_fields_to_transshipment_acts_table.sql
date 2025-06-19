alter table if exists transshipment_acts
    add column if not exists arrival_date date,
    add column if not exists forwarding_termination_date date,
    add column if not exists arrival_point_id uuid,
    add column if not exists forwarding_termination_point_id uuid;

alter table if exists transshipment_acts
    add constraint transshipment_acts_arrival_point_id_fk foreign key (arrival_point_id) references route_nodes (id),
    add constraint transshipment_acts_forwarding_termination_point_id_fk foreign key (forwarding_termination_point_id) references route_nodes (id);

alter table if exists transshipment_acts_aud
    add column if not exists arrival_date date,
    add column if not exists forwarding_termination_date date,
    add column if not exists arrival_point_id uuid,
    add column if not exists forwarding_termination_point_id uuid;
