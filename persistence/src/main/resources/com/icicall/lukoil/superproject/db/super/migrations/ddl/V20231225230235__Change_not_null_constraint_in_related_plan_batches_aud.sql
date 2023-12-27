alter table if exists related_plan_batches_aud
    alter column id set not null;

alter table if exists related_plan_batches_aud
    alter column plan_batch_parent_id drop not null,
    alter column plan_batch_child_id drop not null;
