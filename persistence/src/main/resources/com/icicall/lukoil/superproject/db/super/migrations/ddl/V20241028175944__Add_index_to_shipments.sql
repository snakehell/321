create index if not exists shipments_search_params_idx
    on shipments(lower(waybill_number), lower(vehicle_number), refinery_id, shipment_condition_id,
                 shipment_date, destination_station_id, ccd, material_id);