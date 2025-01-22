create index if not exists transshipment_act_additional_docs_act_id_index on
    transshipment_act_additional_docs(act_id);

create index if not exists external_linked_document_headers_previous_document_id_index
    on external_linked_document_headers(previous_document_id);

create index if not exists shipments_shipment_condition_id_index
    on shipments(shipment_condition_id);
