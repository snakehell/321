create index if not exists transshipment_act_positions_tankerload_position_id_index
    on transshipment_act_positions(tankerload_position_id);

create index if not exists tankerload_positions_tankerload_id_index
    on tankerload_positions(tankerload_id);

create index if not exists tankerload_positions_loading_instruction_id_index
    on tankerload_positions(loading_instruction_id);
