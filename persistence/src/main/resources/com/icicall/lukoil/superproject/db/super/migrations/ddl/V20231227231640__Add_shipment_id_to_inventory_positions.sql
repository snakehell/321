alter table if exists inventory_positions
    add column if not exists shipment_id uuid;

alter table inventory_positions
    add constraint inventory_positions_shipment_id_fk foreign key (shipment_id) references shipments (id);

alter table if exists inventory_positions_aud
    add column if not exists shipment_id uuid;
