create index if not exists transshipment_acts_search_idx
    on transshipment_acts(cast(cargo_type as text), date, shipment_condition_id);
