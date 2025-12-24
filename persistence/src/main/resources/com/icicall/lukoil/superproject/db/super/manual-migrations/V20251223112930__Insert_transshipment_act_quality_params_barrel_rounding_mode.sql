insert into transshipment_act_volume_weight_recalc_params (id, act_id, code, value, uom_id, string_value)
select gen_random_uuid(),
       act.id,
       'BARREL_ROUNDING_MODE',
       null,
       null,
       case
           when conversion_table_code.string_value = '3' then 'HALF_UP'
           when conversion_table_code.string_value not in ('3') then 'DOWN'
           end
from transshipment_acts act
         left join lateral (
    select param.string_value
    from transshipment_act_volume_weight_recalc_params param
    where param.act_id = act.id and param.code = 'CONVERSION_TABLE_NUMBER') conversion_table_code on true
where cargo_type = 'OIL'
  and not exists(select 1
                 from transshipment_act_volume_weight_recalc_params p
                 where p.act_id = act.id and p.code = 'BARREL_ROUNDING_MODE');
