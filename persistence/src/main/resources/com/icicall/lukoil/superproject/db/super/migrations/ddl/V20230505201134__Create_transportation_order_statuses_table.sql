create table if not exists transportation_order_statuses (
    id               uuid       not null,
    code             varchar    not null,
    name             varchar    not null,

    constraint transportation_order_statuses_pk primary key (id),
    constraint transportation_order_statuses_uq unique (code)
);
