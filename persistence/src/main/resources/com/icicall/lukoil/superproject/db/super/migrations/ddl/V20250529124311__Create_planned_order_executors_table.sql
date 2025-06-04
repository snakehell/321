create table if not exists planned_order_executors (
    planned_order_id        uuid not null,
    executor_id             uuid not null,

    constraint planned_order_executors_pk primary key (planned_order_id, executor_id),
    constraint planned_order_executors_planned_order_id_fk foreign key (planned_order_id) references planned_orders (id) on delete cascade,
    constraint planned_order_executors_executor_id_fk foreign key (executor_id) references responsible_persons (id)
);

create table if not exists planned_order_executors_aud (
    rev                     integer not null,
    revtype                 smallint,
    planned_order_id        uuid not null,
    executor_id             uuid not null,

    constraint planned_order_executors_aud_pk primary key (planned_order_id, executor_id, rev),
    constraint planned_order_executors_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
