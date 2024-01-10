create index transshipment_act_positions_shipment_id_index
    on transshipment_act_positions (shipment_id);

create index transshipment_act_positions_act_id_index
    on transshipment_act_positions (act_id);

create index transshipment_act_integration_request_statuses_entity_id_index
    on transshipment_act_integration_request_statuses (entity_id);

create index shipments_shipment_date_index
    on shipments (shipment_date);
