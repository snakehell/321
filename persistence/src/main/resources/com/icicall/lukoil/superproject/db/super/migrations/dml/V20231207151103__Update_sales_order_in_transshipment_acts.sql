update transshipment_acts
set sales_order_id = tap.sales_order_id
    from (select distinct on (ta_p.act_id) ta_p.act_id, ta_p.sales_order_id,
                (select count(distinct sales_order_id)
                 from transshipment_act_positions ta
                 where ta.act_id = ta_p.act_id) as sales_order_count
          from transshipment_act_positions as ta_p
          where ta_p.sales_order_id is not null) as tap
where transshipment_acts.id = tap.act_id and tap.sales_order_count = 1;

update transshipment_acts
set sales_order_position_id = tap.sales_order_position_id
    from (select distinct on (ta_p.act_id) ta_p.act_id, ta_p.sales_order_position_id,
                (select count(distinct sales_order_position_id)
                 from transshipment_act_positions ta
                 where ta.act_id = ta_p.act_id) as sales_order_position_count
          from transshipment_act_positions as ta_p
          where ta_p.sales_order_position_id is not null) as tap
where transshipment_acts.id = tap.act_id and tap.sales_order_position_count = 1;
