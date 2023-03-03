create table if not exists contract_position_incoterms (
    id                              uuid    not null,
    contract_position_id            uuid    not null,
    version                         varchar,
    supply_condition_id             uuid    not null,
    supply_direction_id             uuid    not null,
    supply_direction_addition_id    uuid,

    constraint contract_position_incoterms_pk primary key (id),
    constraint contract_position_incoterms_contract_position_id_fk
        foreign key (contract_position_id) references contract_positions (id) on delete cascade,
    constraint contract_position_incoterms_supply_condition_id_fk
        foreign key (supply_condition_id) references supply_conditions (id),
    constraint contract_position_incoterms_supply_direction_id_fk
        foreign key (supply_direction_id) references supply_directions (id),
    constraint contract_position_incoterms_supply_direction_addition_id_fk
        foreign key (supply_direction_addition_id) references supply_directions (id)
);

create table if not exists contract_position_incoterms_aud (
    id                              uuid    not null,
    rev                             integer not null,
    revtype                         smallint,
    contract_position_id            uuid,
    version                         varchar,
    supply_condition_id             uuid,
    supply_direction_id             uuid,
    supply_direction_addition_id    uuid,

    constraint contract_position_incoterms_aud_pk primary key (id, rev),
    constraint contract_position_incoterms_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
