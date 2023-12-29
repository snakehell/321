alter table if exists related_plan_batches
    add column if not exists id uuid;

alter table if exists related_plan_batches_aud
    add column if not exists id uuid;

alter table if exists related_plan_batches
    add constraint related_plan_batches_plan_batch_child_id_fk foreign key (plan_batch_child_id) references plan_batches (id);
