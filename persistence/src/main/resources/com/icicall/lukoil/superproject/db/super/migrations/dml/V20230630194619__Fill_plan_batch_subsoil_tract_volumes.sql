insert into plan_batch_subsoil_tract_volumes(id, plan_batch_id, subsoil_tract_id)
select md5(random()::text || clock_timestamp()::text)::uuid, p.plan_batch_id, p.subsoil_tract_id
from plan_batches_subsoil_tracts p;
