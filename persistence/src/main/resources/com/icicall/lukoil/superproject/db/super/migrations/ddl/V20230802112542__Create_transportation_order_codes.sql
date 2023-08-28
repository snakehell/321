create table if not exists transportation_order_codes (
    id              uuid    not null,
    transportation_order_id uuid    not null,
    code_type       varchar not null,
    property        varchar,
    value           varchar not null,

    constraint transportation_order_codes_pk primary key (id),
    constraint transportation_order_codes_transportation_order_id_fk
        foreign key (transportation_order_id) references transportation_orders (id)
);

create table if not exists transportation_order_codes_aud (
    id              uuid    not null,
    rev             integer not null,
    revtype         smallint,
    transportation_order_id uuid,
    code_type       varchar,
    property        varchar,
    value           varchar,

    constraint transportation_order_codes_aud_pk primary key (id, rev),
    constraint transportation_order_codes_rev_fk foreign key (rev) references custom_revinfo(id)
);
