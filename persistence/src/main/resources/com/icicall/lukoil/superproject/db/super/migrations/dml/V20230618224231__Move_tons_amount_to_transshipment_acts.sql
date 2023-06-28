with amounts as (
    select a.transshipment_act_id, a.value as value_ton, a.uom_id as ton_uom_id
    from transshipment_act_amounts a
        join uoms u on a.uom_id = u.id
    where u.code = '122'
)
update transshipment_acts as a
    set value = amounts.value_ton, uom_id = amounts.ton_uom_id
from amounts
where a.id = amounts.transshipment_act_id;

delete from transshipment_act_amounts
using uoms
where transshipment_act_amounts.uom_id = uoms.id
    and uoms.code = '122';
