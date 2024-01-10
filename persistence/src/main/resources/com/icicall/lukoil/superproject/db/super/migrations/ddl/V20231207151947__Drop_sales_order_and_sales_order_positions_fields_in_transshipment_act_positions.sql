alter table if exists transshipment_act_positions
    drop column sales_order_id;

alter table if exists transshipment_act_positions_aud
    drop column sales_order_id;

alter table if exists transshipment_act_positions
    drop column sales_order_position_id;

alter table if exists transshipment_act_positions_aud
    drop column sales_order_position_id;
