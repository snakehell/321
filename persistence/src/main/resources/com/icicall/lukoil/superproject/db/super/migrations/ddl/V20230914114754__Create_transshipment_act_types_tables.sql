create table if not exists transshipment_act_types (
    id          uuid    not null,
    name        varchar not null,
    action_type varchar not null,

    constraint transshipment_act_types_pk primary key (id)
);

create table if not exists transshipment_act_types_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    name        varchar,
    action_type varchar,

    constraint transshipment_act_types_aud_pk primary key (id, rev),
    constraint transshipment_act_types_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists transshipment_act_type_shipment_conditions (
    transshipment_act_type_id   uuid    not null,
    shipment_condition_id       uuid    not null,

    constraint transshipment_act_type_shipment_conditions_pk primary key (transshipment_act_type_id, shipment_condition_id),
    constraint transshipment_act_type_shipment_conditions_trans_act_type_id_fk
        foreign key (transshipment_act_type_id) references transshipment_act_types (id),
    constraint transshipment_act_type_shipment_conditions_shipment_cond_id_fk
        foreign key (shipment_condition_id) references shipment_conditions (id)
);

create table if not exists transshipment_act_type_shipment_conditions_aud (
    rev                         integer     not null,
    revtype                     smallint,
    transshipment_act_type_id   uuid        not null,
    shipment_condition_id       uuid        not null,

    constraint transshipment_act_type_shipment_conditions_aud_pk primary key (transshipment_act_type_id, shipment_condition_id, rev),
    constraint transshipment_act_type_shipment_conditions_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
