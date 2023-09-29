create table if not exists related_plan_batches (
    plan_batch_parent_id    integer    not null,
    plan_batch_child_id     integer    not null,

    constraint related_plan_batches_pk primary key (plan_batch_parent_id, plan_batch_child_id),
    constraint related_plan_batches_plan_batch_parent_id_fk foreign key (plan_batch_parent_id) references plan_batches (id)
);

create table if not exists related_plan_batches_aud (
    rev                     integer     not null,
    revtype                 smallint,
    plan_batch_parent_id    integer     not null,
    plan_batch_child_id     integer     not null,

    constraint related_plan_batches_aud_pk primary key (plan_batch_parent_id, plan_batch_child_id, rev),
    constraint related_plan_batches_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
