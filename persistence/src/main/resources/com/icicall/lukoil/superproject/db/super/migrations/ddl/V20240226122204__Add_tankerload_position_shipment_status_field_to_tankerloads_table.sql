alter table if exists tankerload_positions
    add column if not exists tankerload_position_shipment_status varchar;

alter table if exists tankerload_positions_aud
    add column if not exists tankerload_position_shipment_status varchar;
