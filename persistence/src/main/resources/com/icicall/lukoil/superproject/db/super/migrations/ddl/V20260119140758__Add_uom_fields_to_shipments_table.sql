alter table if exists shipments
    add column if not exists weight_uom_code varchar,
    add column if not exists net_weight_uom_code varchar;

alter table if exists shipments_aud
    add column if not exists weight_uom_code varchar,
    add column if not exists net_weight_uom_code varchar;
