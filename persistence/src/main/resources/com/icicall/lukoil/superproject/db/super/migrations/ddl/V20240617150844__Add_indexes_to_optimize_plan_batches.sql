create index if not exists transshipment_act_positions_plan_batch_id_index
    on transshipment_act_positions (plan_batch_id);

create index if not exists order_services_shipping_document_id_index
    on order_services (shipping_document_id);

create index if not exists plan_batch_integration_request_statuses_entity_id_index
    on plan_batch_integration_request_statuses (entity_id);

create index if not exists tankerload_positions_plan_batch_id_index
    on tankerload_positions (plan_batch_id);

create index if not exists subsoil_licences_tract_id_index
    on subsoil_licences (tract_id);

create index if not exists transportation_orders_plan_batch_id_index
    on transportation_orders (plan_batch_id);
