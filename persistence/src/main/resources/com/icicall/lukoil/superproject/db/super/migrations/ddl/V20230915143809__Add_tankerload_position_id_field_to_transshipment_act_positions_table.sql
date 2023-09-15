alter table if exists transshipment_act_positions
    add column if not exists tankerload_position_id uuid;

alter table transshipment_act_positions
    add constraint transshipment_act_positions_tankerload_position_id_fk
        foreign key (tankerload_position_id) references tankerload_positions (id);

alter table if exists transshipment_act_positions_aud
    add column if not exists tankerload_position_id uuid;
