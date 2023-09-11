create table if not exists transport_hubs (
    id      uuid    not null,
    name    varchar not null,
    active  boolean not null,

    constraint transport_hubs_pk primary key (id)
);

create table if not exists transport_hubs_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    name        varchar,
    active      boolean,

    constraint transport_hubs_aud_pk primary key (id, rev),
    constraint transport_hubs_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists transport_hub_units (
    id                      uuid    not null,
    transport_hub_id        uuid    not null,
    cargo_type              varchar,
    route_node_id           uuid    not null,
    shipment_condition_id   uuid    not null,

    constraint transport_hub_units_pk primary key (id),
    constraint transport_hub_units_transport_hub_id_fk foreign key (transport_hub_id) references transport_hubs (id),
    constraint transport_hub_units_route_node_id_fk foreign key (route_node_id) references route_nodes (id),
    constraint transport_hub_units_shipment_condition_id_fk
        foreign key (shipment_condition_id) references shipment_conditions (id)
);

create table if not exists transport_hub_units_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    transport_hub_id        uuid,
    cargo_type              varchar,
    route_node_id           uuid,
    shipment_condition_id   uuid,

    constraint transport_hub_units_aud_pk primary key (id, rev),
    constraint transport_hub_units_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
