update plan_batches
set destination_country_id = pb.country_id
from (select c.country_id,
             pb.id
      from plan_batches pb
      join counterparties c on pb.customer_id = c.id
      join business_operations bo on pb.business_operation_id = bo.id
      where bo.plan_batch_type in ('COMMISSION_OIL_WITHOUT_TRANSPORTATION', 'COMMISSION_OIL_WITH_TRANSPORTATION')
        and pb.destination_country_id is null
        and not pb.deleted) as pb
where plan_batches.id = pb.id;
