create table if not exists shortage_allocations (
    id                              uuid            not null,
    inventory_position_id           uuid            not null,
    transshipment_act_position_id   uuid            not null,
    value                           numeric(16, 3)  not null,

    constraint shortage_allocations_pk primary key (id),
    constraint shortage_allocations_inventory_position_id_fk
        foreign key (inventory_position_id) references inventory_positions (id),
    constraint shortage_allocations_transshipment_act_position_id_fk
        foreign key (transshipment_act_position_id) references transshipment_act_positions (id)
);

create table if not exists shortage_allocations_aud (
    id                              uuid             not null,
    rev                             integer          not null,
    revtype                         smallint,
    inventory_position_id           uuid,
    transshipment_act_position_id   uuid,
    value                           numeric(16, 3),

    constraint shortage_allocations_aud_pk primary key (id, rev),
    constraint shortage_allocations_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
