alter table if exists related_plan_batches
    drop constraint related_plan_batches_pk;

alter table if exists related_plan_batches
    add constraint related_plan_batches_pk primary key (id);

alter table if exists related_plan_batches_aud
    drop constraint if exists related_plan_batches_aud_pk;

alter table if exists related_plan_batches_aud
    add constraint related_plan_batches_aud_pk primary key (id, rev);
