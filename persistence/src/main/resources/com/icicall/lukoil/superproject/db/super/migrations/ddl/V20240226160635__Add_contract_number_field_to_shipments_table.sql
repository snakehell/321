alter table if exists shipments
    add column if not exists contract_number varchar;

alter table if exists shipments_aud
    add column if not exists contract_number varchar;
