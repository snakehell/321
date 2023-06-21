alter table if exists shipments
    add column if not exists border_crossing_station_id uuid;

alter table shipments
    add constraint shipments_border_crossing_station_id_fk foreign key (border_crossing_station_id) references route_nodes (id);

alter table if exists shipments_aud
    add column if not exists border_crossing_station_id uuid;
