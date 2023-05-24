alter table if exists transportation_orders
    add column if not exists route_id uuid;

alter table transportation_orders
    add constraint transportation_orders_route_id_fk foreign key (route_id) references routes (id);

alter table if exists transportation_orders_aud
    add column if not exists route_id uuid;
