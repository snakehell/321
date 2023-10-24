update tankerload_positions tp
set sales_contract_id = pb.sales_contract_id
from plan_batches pb
where tp.plan_batch_id = pb.id and tp.sales_contract_id is null and pb.sales_contract_id is not null and pb.cargo_type = 'OIL';
