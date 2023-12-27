update related_plan_batches rpb
set id = md5(random()::text || clock_timestamp()::text)::uuid;

update related_plan_batches_aud aud
set id = (select id
          from related_plan_batches rpb
          where rpb.plan_batch_parent_id = aud.plan_batch_parent_id
            and rpb.plan_batch_child_id = aud.plan_batch_child_id);
