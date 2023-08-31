create table if not exists cargo_flows (
    id                    uuid not null,
    producer_id           uuid not null,
    departure_point_id    uuid not null,
    destination_point_id  uuid,
    sales_places_id       uuid,
    compounding_condition varchar,
    market                varchar,

    constraint cargo_flows_pk primary key (id),
    constraint cargo_flows_uq unique (producer_id, departure_point_id, sales_places_id),
    constraint cargo_flows_producer_id_fk foreign key (producer_id) references counterparties (id),
    constraint cargo_flows_departure_point_id_fk foreign key (departure_point_id) references route_nodes (id),
    constraint cargo_flows_destination_point_id_fk foreign key (destination_point_id) references route_nodes (id),
    constraint cargo_flows_sales_places_id_fk foreign key (sales_places_id) references sales_places (id)
);

create table if not exists cargo_flows_aud (
    id                    uuid    not null,
    rev                   integer not null,
    revtype               smallint,
    producer_id           uuid,
    departure_point_id    uuid,
    destination_point_id  uuid,
    sales_places_id       uuid,
    compounding_condition varchar,
    market                varchar,

    constraint cargo_flows_aud_pk primary key (id, rev),
    constraint cargo_flows_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
