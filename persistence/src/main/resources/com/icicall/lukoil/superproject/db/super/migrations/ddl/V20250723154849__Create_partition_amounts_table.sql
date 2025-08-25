create table if not exists partition_amounts (
    id                              uuid              not null,
    partition_start                 date              not null,
    amount                          numeric(19, 3),
    planned_order_item_id           uuid              not null,

    constraint partition_amounts_pk primary key (id),
    constraint partition_amounts_planned_order_item_id_fk foreign key (planned_order_item_id)
        references planned_order_items(id) on delete cascade
);

create table if not exists partition_amounts_aud (
    id                              uuid              not null,
    rev                             integer           not null,
    revtype                         smallint,
    partition_start                 date,
    amount                          numeric(19, 3),
    planned_order_item_id           uuid,

    constraint partition_amounts_aud_pk primary key (id, rev),
    constraint partition_amounts_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
