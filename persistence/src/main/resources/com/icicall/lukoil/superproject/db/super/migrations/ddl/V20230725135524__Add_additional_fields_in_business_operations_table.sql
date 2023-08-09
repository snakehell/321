alter table if exists business_operations
    add column if not exists market varchar,
    add column if not exists plan_batch_type varchar,
    add column if not exists shipment_condition_id uuid;

alter table if exists business_operations
    add constraint business_operations_shipment_condition_id_fk
            foreign key (shipment_condition_id) references shipment_conditions (id);

alter table if exists business_operations_aud
    add column if not exists market varchar,
    add column if not exists plan_batch_type varchar,
    add column if not exists shipment_condition_id uuid;
