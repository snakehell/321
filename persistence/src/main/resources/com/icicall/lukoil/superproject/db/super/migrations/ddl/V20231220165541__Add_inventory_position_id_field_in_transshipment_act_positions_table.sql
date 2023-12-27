alter table if exists transshipment_act_positions
    add column if not exists inventory_position_id uuid;

alter table if exists transshipment_act_positions
    add constraint transshipment_act_positions_inventory_position_id_fk foreign key (inventory_position_id) references inventory_positions (id);

alter table if exists transshipment_act_positions_aud
    add column if not exists inventory_position_id uuid;
