create table if not exists plan_batches (
    id                      serial,
    external_code           varchar,
    creation_date           date    not null,
    business_operation_id   uuid    not null,
    cargo_type              varchar not null,
    oil_type_id             uuid,
    material_id             uuid    not null,
    quantity_net            numeric(16, 3)  not null,
    uom_id                  uuid    not null,
    shipping_period         date,
    sales_contract_id       uuid,
    sales_contract_position_id  uuid,
    sales_order_id          uuid,
    sales_order_position_id uuid,
    purchase_contract_id    uuid,
    purchase_contract_position_id   uuid,
    supply_condition_id     uuid,
    supply_direction_id     uuid,
    departure_point_id      uuid,
    destination_point_id    uuid,
    planning_company_id     uuid    not null,
    producer_id             uuid,
    consignee_id            uuid,
    customer_id             uuid,
    shipment_condition_id   uuid,
    deleted                 boolean not null,

    constraint plan_batches_pk primary key (id),
    constraint plan_batches_business_operation_id_fk
        foreign key (business_operation_id) references business_operations (id),
    constraint plan_batches_business_oil_type_id_fk
        foreign key (oil_type_id) references oil_types (id),
    constraint plan_batches_material_id_fk
        foreign key (material_id) references material_technical_resources (id),
    constraint plan_batches_uom_id_fk
        foreign key (uom_id) references uoms (id),
    constraint plan_batches_sales_contract_id_fk
        foreign key (sales_contract_id) references contracts (id),
    constraint plan_batches_sales_contract_position_id_fk
        foreign key (sales_contract_position_id) references contract_positions (id),
    constraint plan_batches_sales_order_id_fk
        foreign key (sales_order_id) references contracts (id),
    constraint plan_batches_sales_order_position_id_fk
        foreign key (sales_order_position_id) references contract_positions (id),
    constraint plan_batches_purchase_contract_id_fk
        foreign key (purchase_contract_id) references contracts (id),
    constraint plan_batches_purchase_contract_position_id_fk
        foreign key (purchase_contract_position_id) references contract_positions (id),
    constraint plan_batches_supply_condition_id_fk
        foreign key (supply_condition_id) references supply_conditions (id),
    constraint plan_batches_supply_direction_id_fk
        foreign key (supply_direction_id) references supply_directions (id),
    constraint plan_batches_departure_point_id_fk
        foreign key (departure_point_id) references route_nodes (id),
    constraint plan_batches_destination_point_id_fk
        foreign key (destination_point_id) references route_nodes (id),
    constraint plan_batches_planning_company_id_fk
        foreign key (planning_company_id) references counterparties (id),
    constraint plan_batches_producer_id_fk
        foreign key (producer_id) references counterparties (id),
    constraint plan_batches_consignee_id_fk
        foreign key (consignee_id) references counterparties (id),
    constraint plan_batches_customer_id_fk
        foreign key (customer_id) references counterparties (id),
    constraint plan_batches_shipment_condition_id_fk
        foreign key (shipment_condition_id) references shipment_conditions (id)
);

create table if not exists plan_batches_aud (
    id                      integer not null,
    rev                     integer not null,
    revtype                 smallint,
    external_code           varchar,
    creation_date           date,
    business_operation_id   uuid,
    cargo_type              varchar,
    oil_type_id             uuid,
    material_id             uuid,
    quantity_net            numeric(16, 3),
    uom_id                  uuid,
    shipping_period         date,
    sales_contract_id       uuid,
    sales_contract_position_id  uuid,
    sales_order_id          uuid,
    sales_order_position_id uuid,
    purchase_contract_id    uuid,
    purchase_contract_position_id   uuid,
    supply_condition_id     uuid,
    supply_direction_id     uuid,
    departure_point_id      uuid,
    destination_point_id    uuid,
    planning_company_id     uuid,
    producer_id             uuid,
    consignee_id            uuid,
    customer_id             uuid,
    shipment_condition_id   uuid,
    deleted                 boolean,

    constraint plan_batches_aud_pk primary key (id, rev),
    constraint plan_batches_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
