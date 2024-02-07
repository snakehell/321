create index if not exists to_integration_request_statuses_entity_id_index
    on transportation_order_integration_request_statuses (entity_id);

create index if not exists to_integration_request_statuses_integration_request_id_index
    on transportation_order_integration_request_statuses (integration_request_id);

create index if not exists transshipment_acts_shipment_condition_id_index
    on transshipment_acts (shipment_condition_id);
