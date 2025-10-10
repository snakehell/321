create index if not exists shipments_material_id_refinery_id_shipment_date_index
    on shipments(material_id, refinery_id, shipment_date);
