create table if not exists custom_cargo_declarations (
    id                              uuid    not null,
    number                          varchar not null,
    contract_number                 varchar not null,
    contract_reg_number             varchar not null,
    country_code                    varchar not null,
    recipient_id                    uuid    not null,
    customer_id                     uuid    not null,
    supply_condition_id             uuid    not null,
    supply_direction_id             uuid    not null,
    external_number                 varchar not null,

    constraint ccd_pk primary key (id),
    constraint ccd_uq unique (number),
    constraint ccd_recipient_id_fk foreign key (recipient_id) references counterparties (id),
    constraint ccd_customer_id_fk foreign key (customer_id) references counterparties (id),
    constraint ccd_supply_condition_id_fk foreign key (supply_condition_id) references supply_conditions (id),
    constraint ccd_supply_direction_id_fk foreign key (supply_direction_id) references supply_directions (id)
);

create table if not exists custom_cargo_declarations_aud (
    id                              uuid    not null,
    rev                             integer not null,
    revtype                         smallint,
    number                          varchar,
    contract_number                 varchar,
    contract_reg_number             varchar,
    country_code                    varchar,
    recipient_id                    uuid,
    customer_id                     uuid,
    supply_condition_id             uuid,
    supply_direction_id             uuid,
    external_number                 varchar,

    constraint ccd_aud_pk primary key (id, rev),
    constraint ccd_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists custom_cargo_declaration_positions (
    id                                  uuid    not null,
    ccd_id                              uuid    not null,
    position_number                     integer not null,
    quantity                            numeric(19, 3) not null,
    uom_id                              uuid    not null,
    statistical_item_number             varchar not null,
    description                         varchar not null,

    constraint ccd_positions_pk primary key (id),
    constraint ccd_positions_ccd_id_fk foreign key (ccd_id) references custom_cargo_declarations (id),
    constraint ccd_positions_uom_id_fk foreign key (uom_id) references uoms (id)
);

create table if not exists custom_cargo_declaration_positions_aud (
    id                                  uuid    not null,
    rev                                 integer not null,
    revtype                             smallint,
    ccd_id                              uuid,
    position_number                     integer,
    quantity                            numeric(19, 3),
    uom_id                              uuid,
    statistical_item_number             varchar,
    description                         varchar,

    constraint ccd_positions_aud_pk primary key (id, rev),
    constraint ccd_positions_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
