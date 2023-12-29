alter table if exists transshipment_act_uploads
    add column if not exists transport_leg              varchar,
    add column if not exists operation                  varchar,
    add column if not exists shipment_code              varchar,
    add column if not exists route_telegram             varchar,
    add column if not exists transshipment_point_code   varchar,
    add column if not exists shipment_condition_code    varchar,
    add column if not exists uom_code                   varchar;
