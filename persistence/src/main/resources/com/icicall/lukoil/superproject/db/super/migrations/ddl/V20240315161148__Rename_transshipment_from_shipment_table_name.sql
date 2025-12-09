alter table if exists transshipment_acts
    rename column transshipment_from_shipment to technical_transshipment_shift;

alter table if exists transshipment_acts_aud
    rename column transshipment_from_shipment to technical_transshipment_shift;
