update related_plan_batches_aud
set id = md5(random()::text || clock_timestamp()::text)::uuid
where id is null;
