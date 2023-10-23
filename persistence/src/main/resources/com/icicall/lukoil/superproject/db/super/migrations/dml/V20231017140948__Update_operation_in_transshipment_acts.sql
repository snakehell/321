update transshipment_acts
set operation = 'RECEIPT'
where operation is null and transshipment_act_type_id = (select id from transshipment_act_types where name = 'Акт приема');

update transshipment_acts
set operation = 'DISPATCH'
where operation is null and transshipment_act_type_id in (select id from transshipment_act_types where name not in ('Акт приема', 'Коносамент'));

update transshipment_acts ta
set operation = 'RECEIPT'
from transshipment_act_positions tap, plan_batches pb
where ta.id = tap.act_id and tap.plan_batch_id = pb.id
    and ta.operation is null and ta.transshipment_act_type_id = (select id from transshipment_act_types where name = 'Коносамент')
    and pb.business_operation_id = (select id from business_operations where code = '102050');

update transshipment_acts
set operation = 'DISPATCH'
where operation is null and transshipment_act_type_id = (select id from transshipment_act_types where name = 'Коносамент');
