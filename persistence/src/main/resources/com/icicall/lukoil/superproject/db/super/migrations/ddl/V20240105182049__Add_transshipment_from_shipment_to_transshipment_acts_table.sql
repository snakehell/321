alter table if exists transshipment_acts
    add column if not exists transshipment_from_shipment boolean not null default false;

alter table if exists transshipment_acts_aud
    add column if not exists transshipment_from_shipment boolean;
