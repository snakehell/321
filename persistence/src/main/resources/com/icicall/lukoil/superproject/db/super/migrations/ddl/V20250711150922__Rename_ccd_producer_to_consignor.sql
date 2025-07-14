alter table if exists custom_cargo_declarations
    rename column producer_id to consignor_id;

alter table if exists custom_cargo_declarations_aud
    rename column producer_id to consignor_id;

alter table if exists custom_cargo_declarations
    rename constraint custom_cargo_declarations_producer_id_fk to custom_cargo_declarations_consignor_id_fk;
