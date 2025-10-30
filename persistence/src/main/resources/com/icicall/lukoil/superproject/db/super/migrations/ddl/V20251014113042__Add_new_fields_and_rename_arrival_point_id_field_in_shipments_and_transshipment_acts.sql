alter table if exists shipments
    rename column arrival_point_id to border_crossing_point_id;

alter table if exists shipments_aud
    rename column arrival_point_id to border_crossing_point_id;

alter table if exists shipments
    rename constraint shipments_arrival_point_id_fk to shipments_border_crossing_point_id_fk;

alter table if exists shipments
    add column if not exists border_crossing_date date,
    add column if not exists arrival_point_id uuid;

alter table if exists shipments
    add constraint shipments_arrival_point_id_fk
    foreign key (arrival_point_id) references route_nodes (id);

alter table if exists shipments_aud
    add column if not exists border_crossing_date date,
    add column if not exists arrival_point_id uuid;

alter table if exists transshipment_acts
    rename column arrival_point_id to border_crossing_point_id;

alter table if exists transshipment_acts_aud
    rename column arrival_point_id to border_crossing_point_id;

alter table if exists transshipment_acts
    rename constraint transshipment_acts_arrival_point_id_fk to transshipment_acts_border_crossing_point_id_fk;

alter table if exists transshipment_acts
    add column if not exists border_crossing_date date,
    add column if not exists arrival_point_id uuid;

alter table if exists transshipment_acts
    add constraint transshipment_acts_arrival_point_id_fk
    foreign key (arrival_point_id) references route_nodes (id);

alter table if exists transshipment_acts_aud
    add column if not exists border_crossing_date date,
    add column if not exists arrival_point_id uuid;
