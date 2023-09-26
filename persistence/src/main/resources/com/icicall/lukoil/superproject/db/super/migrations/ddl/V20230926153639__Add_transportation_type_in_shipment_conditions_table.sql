alter table if exists shipment_conditions
    add column if not exists transportation_type varchar;
