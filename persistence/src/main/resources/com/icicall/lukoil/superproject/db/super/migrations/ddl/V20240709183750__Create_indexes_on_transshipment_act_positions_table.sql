create index if not exists transshipment_act_positions_act_id_plan_batch_id_index
    on transshipment_act_positions(act_id, plan_batch_id)
    where not deleted;

create index if not exists transshipment_act_positions_shipment_id_prev_act_id_index
    on transshipment_act_positions(shipment_id, previous_act_id)
    where not deleted;
