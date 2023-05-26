alter table if exists shipment_conditions
    add column if not exists visible boolean not null default true;
