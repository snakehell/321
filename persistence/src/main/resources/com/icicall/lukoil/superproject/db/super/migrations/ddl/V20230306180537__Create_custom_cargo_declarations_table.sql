create table if not exists custom_cargo_declarations (
    id                              uuid    not null,
    number                          varchar not null,
    contract_id                     uuid not null,
    contract_reg_number             varchar not null,
    country_code                    varchar not null,
    recipient_id                    uuid    not null,
    customer_id                     uuid    not null,
    supply_condition_id             uuid    not null,
    supply_direction_id             uuid    not null,
    external_number                 varchar not null,

    constraint custom_cargo_declarations_pk primary key (id),
    constraint custom_cargo_declarations_uq unique (number),
    constraint custom_cargo_declarations_contract_id_fk foreign key (contract_id) references contracts (id),
    constraint custom_cargo_declarations_recipient_id_fk foreign key (recipient_id) references counterparties (id),
    constraint custom_cargo_declarations_customer_id_fk foreign key (customer_id) references counterparties (id),
    constraint custom_cargo_declarations_supply_condition_id_fk foreign key (supply_condition_id) references supply_conditions (id),
    constraint custom_cargo_declarations_supply_direction_id_fk foreign key (supply_direction_id) references supply_directions (id)
);

create table if not exists custom_cargo_declarations_aud (
    id                              uuid    not null,
    rev                             integer not null,
    revtype                         smallint,
    number                          varchar,
    contract_id                     uuid,
    contract_reg_number             varchar,
    country_code                    varchar,
    recipient_id                    uuid,
    customer_id                     uuid,
    supply_condition_id             uuid,
    supply_direction_id             uuid,
    external_number                 varchar,

    constraint custom_cargo_declarations_aud_pk primary key (id, rev),
    constraint custom_cargo_declarations_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);

create table if not exists custom_cargo_declaration_positions (
    id                                  uuid    not null,
    custom_cargo_declaration_id         uuid    not null,
    position_number                     integer not null,
    quantity                            numeric(19, 3) not null,
    uom_id                              uuid    not null,
    statistical_item_number             varchar not null,
    description                         varchar not null,

    constraint custom_cargo_declarations_positions_pk primary key (id),
    constraint custom_cargo_declarations_positions_ccd_id_fk foreign key (custom_cargo_declaration_id) references custom_cargo_declarations (id),
    constraint custom_cargo_declarations_positions_uom_id_fk foreign key (uom_id) references uoms (id)
);

create table if not exists custom_cargo_declaration_positions_aud (
    id                                  uuid    not null,
    rev                                 integer not null,
    revtype                             smallint,
    custom_cargo_declaration_id         uuid,
    position_number                     integer,
    quantity                            numeric(19, 3),
    uom_id                              uuid,
    statistical_item_number             varchar,
    description                         varchar,

    constraint custom_cargo_declarations_positions_aud_pk primary key (id, rev),
    constraint custom_cargo_declarations_positions_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
