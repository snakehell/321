create table if not exists shipments
(
    id                     uuid             not null,
    code                   varchar          not null,
    sales_market           varchar,
    shipment_order         varchar          not null,
    shipment_request       varchar,
    position_number        varchar          not null,
    shipment_date          date,
    ccd                    varchar,
    material_id            uuid             not null,
    weight                 numeric(19, 3),
    net_weight             numeric(19, 6),
    quantity               numeric(19),
    waybill_number         varchar,
    vehicle_number         varchar,
    move_category          varchar,
    shipment_condition_id  uuid,
    departure_station_id   uuid,
    destination_station_id uuid,
    refinery_id            uuid             not null,
    shipper_id             uuid,
    consignee_id           uuid,
    forwarder_id           uuid,
    resource_owner_id      uuid,
    confirmed              boolean          not null,
    payer_id               uuid,
    certificate_of_quality varchar,
    ticket_code            varchar,
    route_telegram_number  varchar,

    constraint shipments_pkey primary key (id),
    constraint shipments_code_uq unique (code),
    constraint shipments_shipment_condition_id_fk
    foreign key (shipment_condition_id) references shipment_conditions,
    constraint shipments_material_id_fk
    foreign key (material_id) references material_technical_resources,
    constraint shipments_departure_station_id_fk
    foreign key (departure_station_id) references route_nodes,
    constraint shipments_destination_station_id_fk
    foreign key (destination_station_id) references route_nodes,
    constraint shipments_refinery_id_fk
    foreign key (refinery_id) references counterparties,
    constraint shipments_shipper_id_fk
    foreign key (shipper_id) references counterparties,
    constraint shipments_consignee_id_fk
    foreign key (consignee_id) references counterparties,
    constraint shipments_forwarder_id_fk
    foreign key (forwarder_id) references counterparties,
    constraint shipments_resource_owner_id_fk
    foreign key (resource_owner_id) references counterparties,
    constraint shipments_payer_id_fk
    foreign key (payer_id) references counterparties
    );

create table if not exists shipments_aud
(
    id                     uuid    not null,
    rev                    integer not null,
    revtype                smallint,
    code                   varchar,
    sales_market           varchar,
    shipment_order         varchar,
    shipment_request       varchar,
    position_number        varchar,
    shipment_date          date,
    ccd                    varchar,
    material_id            uuid,
    weight                 numeric(19, 3),
    net_weight             numeric(19, 6),
    quantity               numeric(19),
    waybill_number         varchar,
    vehicle_number         varchar,
    move_category          varchar,
    shipment_condition_id  uuid,
    departure_station_id   uuid,
    destination_station_id uuid,
    refinery_id            uuid,
    shipper_id             uuid,
    consignee_id           uuid,
    forwarder_id           uuid,
    resource_owner_id      uuid,
    confirmed              boolean,
    payer_id               uuid,
    certificate_of_quality varchar,
    ticket_code            varchar,
    route_telegram_number  varchar,

    constraint shipments_aud_pkey primary key (id, rev),
    constraint shipments_aud_rev_fk foreign key (rev) references custom_revinfo
    )
