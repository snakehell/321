create index if not exists sd_integration_request_statuses_entity_id_index
    on shipping_document_integration_request_statuses (entity_id);

create index if not exists sd_integration_request_statuses_integration_request_id_index
    on shipping_document_integration_request_statuses (integration_request_id);
