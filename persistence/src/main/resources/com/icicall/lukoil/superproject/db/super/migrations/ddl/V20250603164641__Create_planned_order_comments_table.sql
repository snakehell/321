create table if not exists planned_order_comments (
    id                              uuid              not null,
    sort_number                     integer,
    comment                         varchar           not null,
    planned_order_id                uuid              not null,

    constraint planned_order_comments_pk primary key (id),
    constraint planned_order_comments_planned_order_id_fk foreign key (planned_order_id) references planned_orders(id)
);

create table if not exists planned_order_comments_aud (
    id                              uuid              not null,
    rev                             integer           not null,
    revtype                         smallint,
    sort_number                     integer,
    comment                         varchar,
    planned_order_id                uuid,

    constraint planned_order_comments_aud_pk primary key (id, rev),
    constraint planned_order_comments_rev_fk foreign key (rev) references custom_revinfo (id)
);
