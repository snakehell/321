create table if not exists counterparties_route_nodes (
    counterparty_id uuid not null,
    route_node_id   uuid not null,

    constraint counterparties_route_nodes_pk primary key (counterparty_id, route_node_id),
    constraint counterparties_route_nodes_counterparty_id_fk foreign key (counterparty_id) references counterparties (id),
    constraint counterparties_route_nodes_route_node_id_fk foreign key (route_node_id) references route_nodes (id)
);

create table if not exists counterparties_route_nodes_aud (
    rev             integer not null,
    revtype         smallint,
    counterparty_id uuid    not null,
    route_node_id   uuid    not null,

    constraint counterparties_route_nodes_aud_pk primary key (counterparty_id, route_node_id, rev),
    constraint counterparties_route_nodes_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
