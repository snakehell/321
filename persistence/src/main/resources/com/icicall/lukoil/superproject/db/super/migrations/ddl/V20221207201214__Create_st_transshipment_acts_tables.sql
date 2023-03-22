create table if not exists st_transshipment_acts (
    id                      uuid    not null,
    number                  varchar not null,
    date                    date    not null,
    operation               varchar not null,
    transshipment_point_id  uuid    not null,
    destination_point_id    uuid,
    shipment_condition_id   uuid,

    constraint st_transshipment_acts_pk primary key (id),
    constraint st_transshipment_acts_transshipment_point_id_fk
        foreign key (transshipment_point_id) references route_nodes (id),
    constraint st_transshipment_acts_destination_point_id_fk
        foreign key (destination_point_id) references route_nodes (id),
    constraint st_transshipment_acts_shipment_condition_id_fk
        foreign key (shipment_condition_id) references shipment_conditions (id)
);

create table if not exists st_transshipment_acts_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    number                  varchar,
    date                    date,
    operation               varchar,
    transshipment_point_id  uuid,
    destination_point_id    uuid,
    shipment_condition_id   uuid,

    constraint st_transshipment_acts_aud_pk primary key (id, rev),
    constraint st_transshipment_acts_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists st_transshipment_act_positions (
    id                          uuid    not null,
    act_id                      uuid    not null,
    external_code               varchar,
    order_number                varchar,
    material_id                 uuid    not null,
    plan_batch_number           varchar,
    deleted                     boolean not null,
    vehicle_code                varchar,
    vehicle_number              varchar,
    route_change_indicator      boolean,
    quantity_net                numeric(16,3)   not null,
    uom_id                      uuid    not null,
    route_telegram_number       varchar,
    route_telegram_date         date,
    container_number            varchar,
    customs_cargo_declaration   varchar,
    act_number_previous         varchar,
    act_date_previous           date,
    vehicle_code_previous       varchar,
    vehicle_number_previous     varchar,
    inventory_batch_prev        varchar,

    constraint st_transshipment_act_positions_pk primary key (id),
    constraint st_transshipment_act_positions_act_id_fk
        foreign key (act_id) references st_transshipment_acts (id),
    constraint st_transshipment_act_positions_material_id_fk
        foreign key (material_id) references material_technical_resources (id),
    constraint st_transshipment_act_positions_uom_id_fk
        foreign key (uom_id) references uoms (id)
);

create table if not exists st_transshipment_act_positions_aud (
    id                          uuid    not null,
    rev                         integer not null,
    revtype                     smallint,
    act_id                      uuid,
    external_code               varchar,
    order_number                varchar,
    material_id                 uuid,
    plan_batch_number           varchar,
    deleted                     boolean,
    vehicle_code                varchar,
    vehicle_number              varchar,
    route_change_indicator      boolean,
    quantity_net                numeric(16,3),
    uom_id                      uuid,
    route_telegram_number       varchar,
    route_telegram_date         date,
    container_number            varchar,
    customs_cargo_declaration   varchar,
    act_number_previous         varchar,
    act_date_previous           date,
    vehicle_code_previous       varchar,
    vehicle_number_previous     varchar,
    inventory_batch_prev        varchar,

    constraint st_transshipment_act_positions_aud_pk primary key (id, rev),
    constraint st_transshipment_act_positions_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists st_transshipment_act_position_add_uoms (
    id                  uuid    not null,
    act_position_id     uuid    not null,
    quantity            numeric(16,3)   not null,
    uom_id              uuid    not null,

    constraint st_transshipment_act_position_add_uoms_pk primary key (id),
    constraint st_transshipment_act_position_add_uoms_act_position_id_fk
       foreign key (act_position_id) references st_transshipment_act_positions (id),
    constraint st_transshipment_act_position_add_uoms_uom_id_fk
       foreign key (uom_id) references uoms (id)
);

create table if not exists st_transshipment_act_position_add_uoms_aud (
    id                  uuid    not null,
    rev                 integer not null,
    revtype             smallint,
    act_position_id     uuid,
    quantity            numeric(16,3),
    uom_id              uuid,

    constraint st_transshipment_act_position_add_uoms_aud_pk primary key (id, rev),
    constraint st_transshipment_act_position_add_uoms_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists st_transshipment_act_volume_weight_recalc_params (
    id          uuid    not null,
    act_id      uuid    not null,
    code        varchar not null,
    value       numeric(16,6)   not null,
    uom_id      uuid,

    constraint st_transshipment_act_volume_weight_recalc_params_pk primary key (id),
    constraint st_transshipment_act_volume_weight_recalc_params_act_id_fk
       foreign key (act_id) references st_transshipment_acts (id),
    constraint st_transshipment_act_volume_weight_recalc_params_uom_id_fk
       foreign key (uom_id) references uoms (id)
);

create table if not exists st_transshipment_act_volume_weight_recalc_params_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    act_id      uuid,
    code        varchar,
    value       numeric(16,6),
    uom_id      uuid,

    constraint st_transshipment_act_volume_weight_recalc_params_aud_pk primary key (id, rev),
    constraint st_transshipment_act_volume_weight_recalc_params_aud_rev_fk
        foreign key (rev) references custom_revinfo (id)
);
