drop table if exists transshipment_act_volume_weight_recalc_params_aud;
drop table if exists transshipment_act_volume_weight_recalc_params;
drop table if exists transshipment_act_position_add_uoms_aud;
drop table if exists transshipment_act_position_add_uoms;
drop table if exists transshipment_act_positions_aud;
drop table if exists transshipment_act_positions;
drop table if exists transshipment_acts_aud;
drop table if exists transshipment_acts;

create table if not exists transshipment_acts (
    id                      uuid    not null,
    number                  varchar not null,
    date                    date    not null,
    operation               varchar not null,
    cargo_type              varchar not null,
    material_id             uuid    not null,
    shipment_condition_id   uuid    not null,
    transshipment_point_id  uuid    not null,
    destination_point_id    uuid,
    tanker_id               integer,
    vehicle_number          varchar,
    customs_cargo_declaration   varchar,

    constraint transshipment_acts_pk primary key (id),
    constraint transshipment_acts_material_id_fk
        foreign key (material_id) references material_technical_resources (id),
    constraint transshipment_acts_shipment_condition_id_fk
        foreign key (shipment_condition_id) references shipment_conditions (id),
    constraint transshipment_acts_transshipment_point_id_fk
        foreign key (transshipment_point_id) references route_nodes (id),
    constraint transshipment_acts_destination_point_id_fk
        foreign key (destination_point_id) references route_nodes (id),
    constraint transshipment_acts_tanker_id_fk
        foreign key (tanker_id) references tankers (id)
);

create table if not exists transshipment_acts_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    number                  varchar,
    date                    date,
    operation               varchar,
    cargo_type              varchar,
    material_id             uuid,
    shipment_condition_id   uuid,
    transshipment_point_id  uuid,
    destination_point_id    uuid,
    tanker_id               integer,
    vehicle_number          varchar,
    customs_cargo_declaration   varchar,

    constraint transshipment_acts_aud_pk primary key (id, rev),
    constraint transshipment_acts_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists transshipment_act_amounts (
    transshipment_act_id    uuid    not null,
    value                   numeric(16, 3)   not null,
    uom_id                  uuid    not null,

    constraint transshipment_act_amounts_pk primary key (transshipment_act_id, uom_id),
    constraint transshipment_act_amounts_transshipment_act_id_fk
        foreign key (transshipment_act_id) references transshipment_acts (id),
    constraint transshipment_act_amounts_uom_id_fk
        foreign key (uom_id) references uoms (id)
);

create table if not exists transshipment_act_amounts_aud (
    rev                     integer not null,
    revtype                 smallint,
    setordinal              integer,
    transshipment_act_id    uuid,
    value                   numeric(16, 3),
    uom_id                  uuid,

    constraint transshipment_act_amounts_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists transshipment_act_volume_weight_recalc_params (
    id          uuid    not null,
    act_id      uuid    not null,
    code        varchar not null,
    value       numeric(16, 6)  not null,
    uom_id      uuid,

    constraint transshipment_act_volume_weight_recalc_params_pk primary key (id),
    constraint transshipment_act_volume_weight_recalc_params_act_id_fk
        foreign key (act_id) references transshipment_acts (id),
    constraint transshipment_act_volume_weight_recalc_params_uom_id_fk
        foreign key (uom_id) references uoms (id)
);

create table if not exists transshipment_act_volume_weight_recalc_params_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    act_id      uuid,
    code        varchar,
    value       numeric(16, 6),
    uom_id      uuid,

    constraint transshipment_act_volume_weight_recalc_params_aud_pk primary key (id, rev),
    constraint transshipment_act_volume_weight_recalc_params_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists transshipment_act_positions (
    id                          uuid    not null,
    act_id                      uuid    not null,
    previous_act_id             uuid,
    shipment_id                 uuid,
    container_number            varchar,
    sales_order_id              uuid,
    sales_order_position_id     uuid,
    plan_batch_id               integer,
    route_change_indicator      boolean,
    deleted                     boolean not null,

    constraint transshipment_act_positions_pk primary key (id),
    constraint transshipment_act_positions_act_id_fk
       foreign key (act_id) references transshipment_acts (id),
    constraint transshipment_act_positions_previous_act_id_fk
       foreign key (previous_act_id) references transshipment_acts (id),
    constraint transshipment_act_positions_shipment_id_fk
        foreign key (shipment_id) references shipments (id),
    constraint transshipment_act_positions_sales_order_id_fk
        foreign key (sales_order_id) references contracts (id),
    constraint transshipment_act_positions_sales_order_position_id_fk
        foreign key (sales_order_position_id) references contract_positions (id),
    constraint transshipment_act_positions_plan_batch_id_fk
        foreign key (plan_batch_id) references plan_batches (id)
);

create table if not exists transshipment_act_positions_aud (
    id                          uuid    not null,
    rev                         integer not null,
    revtype                     smallint,
    act_id                      uuid,
    previous_act_id             uuid,
    shipment_id                 uuid,
    container_number            varchar,
    sales_order_id              uuid,
    sales_order_position_id     uuid,
    plan_batch_id               integer,
    route_change_indicator      boolean,
    deleted                     boolean,

    constraint transshipment_act_positions_aud_pk primary key (id, rev),
    constraint transshipment_act_positions_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists transshipment_act_position_amounts (
    position_id uuid    not null,
    value       numeric(16, 3)   not null,
    uom_id      uuid    not null,

    constraint transshipment_act_position_amounts_pk primary key (position_id, uom_id),
    constraint transshipment_act_position_amounts_position_id_fk
        foreign key (position_id) references transshipment_act_positions (id),
    constraint transshipment_act_position_amounts_uom_id_fk
        foreign key (uom_id) references uoms (id)
);

create table if not exists transshipment_act_position_amounts_aud (
    rev         integer not null,
    revtype     smallint,
    setordinal  integer,
    position_id uuid,
    value       numeric(16, 3),
    uom_id      uuid,

    constraint transshipment_act_position_amounts_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists transshipment_act_position_codes (
    position_id uuid    not null,
    type        varchar not null,
    value       varchar not null,

    constraint transshipment_act_position_codes_pk primary key (position_id, type),
    constraint transshipment_act_position_codes_position_id_fk
        foreign key (position_id) references transshipment_act_positions (id)
);

create table if not exists transshipment_act_position_codes_aud (
    rev         integer not null,
    revtype     smallint,
    position_id uuid,
    type        varchar,
    value       varchar,

    constraint transshipment_act_position_codes_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
