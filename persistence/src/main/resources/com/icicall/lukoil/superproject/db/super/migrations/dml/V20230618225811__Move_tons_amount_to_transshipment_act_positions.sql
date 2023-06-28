with amounts as (
    select a.position_id, a.value as value_ton, a.uom_id as ton_uom_id
    from transshipment_act_position_amounts a
        join uoms u on a.uom_id = u.id
    where u.code = '122'
)
update transshipment_act_positions as p
    set value = amounts.value_ton, uom_id = amounts.ton_uom_id
from amounts
where p.id = amounts.position_id;

delete from transshipment_act_position_amounts
using uoms
where transshipment_act_position_amounts.uom_id = uoms.id
    and uoms.code = '122';
