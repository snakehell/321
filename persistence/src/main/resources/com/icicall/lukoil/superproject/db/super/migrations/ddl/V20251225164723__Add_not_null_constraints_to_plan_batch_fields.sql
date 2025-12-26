alter table if exists plan_batches
    alter column shipment_condition_id set not null,
    alter column shipping_period set not null;
