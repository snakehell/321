create table if not exists contracts (
    id                          uuid    not null,
    code                        varchar not null,
    type                        varchar not null,
    creation_date               date    not null,
    username                    varchar not null,
    trade_document_type         varchar,
    start_date                  date    not null,
    end_date                    date    not null,
    sales_organization          varchar,
    distribution_channel        varchar,
    division                    varchar,
    customer_id                 uuid    not null,
    registry_number             varchar not null,
    full_number                 varchar not null,
    additional_agreement_number varchar,
    quantity_conversion_table   varchar,

    constraint contracts_pk primary key (id),
    constraint contracts_uq unique (code),
    constraint contracts_customer_id_fk foreign key (customer_id) references counterparties (id)
);

create table if not exists contracts_aud (
    id                          uuid    not null,
    rev                         integer not null,
    revtype                     smallint,
    code                        varchar,
    type                        varchar,
    creation_date               date,
    username                    varchar,
    trade_document_type         varchar,
    start_date                  date,
    end_date                    date,
    sales_organization          varchar,
    distribution_channel        varchar,
    division                    varchar,
    customer_id                 uuid,
    registry_number             varchar,
    full_number                 varchar,
    additional_agreement_number varchar,
    quantity_conversion_table   varchar,

    constraint contracts_aud_pk primary key (id, rev),
    constraint contracts_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists contract_positions (
    id                  uuid    not null,
    contract_id         uuid    not null,
    position_number     integer not null,
    material_id         uuid    not null,
    quantity            numeric(19, 3)  not null,
    uom_id              uuid    not null,
    supply_condition_id uuid,
    supply_direction_id uuid,
    deleted             boolean not null,

    constraint contract_positions_pk primary key (id),
    constraint contract_positions_contract_id_fk foreign key (contract_id) references contracts (id) on delete cascade,
    constraint contract_positions_material_id_fk foreign key (material_id) references material_technical_resources (id),
    constraint contract_positions_uom_id_fk foreign key (uom_id) references uoms (id),
    constraint contract_positions_supply_condition_id_fk
        foreign key (supply_condition_id) references supply_conditions (id),
    constraint contract_positions_supply_direction_id_fk
        foreign key (supply_direction_id) references supply_directions (id)
);

create table if not exists contract_positions_aud (
    id                  uuid    not null,
    rev                 integer not null,
    revtype             smallint,
    contract_id         uuid,
    position_number     integer,
    material_id         uuid,
    quantity            numeric(19, 3),
    uom_id              uuid,
    supply_condition_id uuid,
    supply_direction_id uuid,
    deleted             boolean,

    constraint contract_positions_aud_pk primary key (id, rev),
    constraint contract_positions_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
