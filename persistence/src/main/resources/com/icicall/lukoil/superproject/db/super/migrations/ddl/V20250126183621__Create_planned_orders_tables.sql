create table if not exists planned_orders (
    id                              uuid              not null,
    status                          varchar           not null,
    period                          date              not null,
    cargo_type                      varchar           not null,
    outgoing_number                 varchar           not null,
    letter_date                     date              not null,
    change_number                   integer           not null,
    type                            varchar           not null,
    transportation_contract_id      uuid,
    last_change_timestamp           timestamp         not null default current_timestamp,

    constraint planned_orders_pk primary key (id),
    constraint planned_orders_contract_id_fk foreign key (transportation_contract_id) references contracts (id)
);

create table if not exists planned_orders_aud (
    id                              uuid              not null,
    rev                             integer           not null,
    revtype                         smallint,
    status                          varchar,
    period                          date,
    cargo_type                      varchar,
    outgoing_number                 varchar,
    letter_date                     date,
    change_number                   integer,
    type                            varchar,
    transportation_contract_id      uuid,
    last_change_timestamp           timestamp,

    constraint planned_orders_aud_pk primary key (id, rev),
    constraint planned_orders_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists planned_order_items (
    id                              uuid              not null,
    product_id                      uuid              not null,
    sales_place_id                  uuid,
    departure_point_id              uuid              not null,
    producer_id                     uuid              not null,
    amount                          numeric(19, 3),
    planned_order_id                uuid              not null,
    type                            varchar           not null,
    direction                       varchar,
    last_change_timestamp           timestamp         not null default current_timestamp,

    constraint planned_order_items_pk primary key (id),
    constraint planned_order_items_product_id_fk foreign key (product_id) references material_technical_resources (id),
    constraint planned_order_items_departure_point_id_fk foreign key (departure_point_id) references route_nodes (id),
    constraint planned_order_items_sales_place_id_fk foreign key (sales_place_id) references sales_places (id),
    constraint planned_order_items_producer_id_fk foreign key (producer_id) references counterparties (id),
    constraint planned_order_items_planned_order_id_fk foreign key (planned_order_id) references planned_orders (id)
);

create table if not exists planned_order_items_aud (
    id                              uuid              not null,
    rev                             integer           not null,
    revtype                         smallint,
    product_id                      uuid,
    sales_place_id                  uuid,
    departure_point_id              uuid,
    producer_id                     uuid,
    amount                          numeric(19, 3),
    planned_order_id                uuid,
    type                            varchar,
    direction                       varchar,
    last_change_timestamp           timestamp,

    constraint planned_order_items_aud_pk primary key (id, rev),
    constraint planned_order_items_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists planned_order_settings (
    id                              uuid              not null,
    product_id                      uuid              not null,
    planned_order_id                uuid              not null,
    last_change_timestamp           timestamp         not null default current_timestamp,

    constraint planned_order_settings_pk primary key (id),
    constraint planned_order_settings_product_id_fk foreign key (product_id) references material_technical_resources (id),
    constraint planned_order_settings_planned_order_id_fk foreign key (planned_order_id) references planned_orders (id)
);

create table if not exists planned_order_settings_aud (
    id                              uuid              not null,
    rev                             integer           not null,
    revtype                         smallint,
    product_id                      uuid,
    planned_order_id                uuid,
    last_change_timestamp           timestamp,

    constraint planned_order_settings_aud_pk primary key (id, rev),
    constraint planned_order_settings_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists producers_route_nodes (
    id                              uuid              not null,
    sort_number                     integer           not null,
    producer_id                     uuid              not null,
    departure_point_id              uuid              not null,
    setting_id                      uuid              not null,
    remains_equal_zero              boolean           not null default false,
    last_change_timestamp           timestamp         not null default current_timestamp,

    constraint producers_route_nodes_pk primary key (id),
    constraint producers_route_nodes_producer_id_fk foreign key (producer_id) references counterparties (id),
    constraint producers_route_nodes_departure_point_id_fk foreign key (departure_point_id) references route_nodes (id),
    constraint producers_route_nodes_setting_id_fk foreign key (setting_id) references planned_order_settings (id)
);

create table if not exists producers_route_nodes_aud (
    id                              uuid              not null,
    rev                             integer           not null,
    revtype                         smallint,
    sort_number                     integer,
    producer_id                     uuid,
    departure_point_id              uuid,
    setting_id                      uuid,
    remains_equal_zero              boolean,
    last_change_timestamp           timestamp,

    constraint producers_route_nodes_aud_pk primary key (id, rev),
    constraint producers_route_nodes_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists setting_sales_places (
    id                              uuid              not null,
    direction                       varchar           not null,
    sales_place_id                  uuid              not null,
    producer_route_node_id          uuid,
    setting_id                      uuid              not null,
    comment                         varchar,
    last_change_timestamp           timestamp         not null default current_timestamp,

    constraint setting_sales_places_pk primary key (id),
    constraint setting_sales_places_sales_place_id_fk foreign key (sales_place_id) references sales_places (id),
    constraint setting_sales_places_producer_route_node_id_fk foreign key (producer_route_node_id) references producers_route_nodes (id),
    constraint setting_sales_places_setting_id_fk foreign key (setting_id) references planned_order_settings (id)
);

create table if not exists setting_sales_places_aud (
    id                              uuid              not null,
    rev                             integer           not null,
    revtype                         smallint,
    direction                       varchar,
    sales_place_id                  uuid,
    producer_route_node_id          uuid,
    setting_id                      uuid,
    comment                         varchar,
    last_change_timestamp           timestamp,

    constraint setting_sales_places_aud_pk primary key (id, rev),
    constraint setting_sales_places_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
