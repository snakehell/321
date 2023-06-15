create table if not exists tankerloads (
    id                      uuid    not null,
    cargo_type              varchar not null,
    departure_point_id      uuid    not null,
    destination_point_id    uuid,
    shipping_date_since     date,
    shipping_date_till      date,
    customer_id             uuid,
    tanker_id               integer,
    planned_gross_loading_volume        numeric(16, 3)  not null,
    planned_gross_loading_volume_uom_id uuid    not null,
    planned_net_loading_volume          numeric(16, 3)  not null,
    planned_net_loading_volume_uom_id   uuid    not null,
    loading_order_position  varchar,
    berth                   varchar,
    loading_instruction     varchar,

    constraint tankerloads_pk primary key (id),
    constraint tankerloads_departure_point_id_fk
        foreign key (departure_point_id) references route_nodes (id),
    constraint tankerloads_destination_point_id_fk
        foreign key (destination_point_id) references route_nodes (id),
    constraint tankerloads_customer_id_fk
        foreign key (customer_id) references counterparties (id),
    constraint tankerloads_tanker_id_fk
        foreign key (tanker_id) references tankers (id),
    constraint tankerloads_planned_gross_loading_volume_uom_id_fk
        foreign key (planned_gross_loading_volume_uom_id) references uoms (id),
    constraint tankerloads_planned_net_loading_volume_uom_id_fk
        foreign key (planned_net_loading_volume_uom_id) references uoms (id)
);

create table if not exists tankerloads_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    cargo_type              varchar,
    departure_point_id      uuid,
    destination_point_id    uuid,
    shipping_date_since     date,
    shipping_date_till      date,
    customer_id             uuid,
    tanker_id               integer,
    planned_gross_loading_volume        numeric(16, 3),
    planned_gross_loading_volume_uom_id uuid,
    planned_net_loading_volume          numeric(16, 3),
    planned_net_loading_volume_uom_id   uuid,
    loading_order_position  varchar,
    berth                   varchar,
    loading_instruction     varchar,

    constraint tankerloads_aud_pk primary key (id, rev),
    constraint tankerloads_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
