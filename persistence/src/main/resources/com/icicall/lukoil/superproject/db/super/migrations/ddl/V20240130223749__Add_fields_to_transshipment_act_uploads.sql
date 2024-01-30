alter table if exists transshipment_act_uploads
    add column if not exists drain_shipment_condition_code      varchar,
    add column if not exists loading_shipment_condition_code    varchar,
    add column if not exists loading_act_number_data            varchar,
    add column if not exists cargo_manifest_stamp_date          varchar,
    add column if not exists loading_container_number           varchar;
