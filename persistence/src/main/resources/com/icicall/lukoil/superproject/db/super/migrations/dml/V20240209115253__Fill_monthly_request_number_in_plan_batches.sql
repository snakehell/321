update plan_batches
set monthly_request_number = 'YYYY'
from business_operations bo
where bo.id = business_operation_id
  and readiness_status = 'COMPLETE'
  and bo.transportable;

update transportation_orders
set monthly_request_number = 'YYYY'
from plan_batches pb
         join business_operations bo on bo.id = pb.business_operation_id
where pb.id = plan_batch_id
  and readiness_status = 'COMPLETE'
  and bo.transportable;
