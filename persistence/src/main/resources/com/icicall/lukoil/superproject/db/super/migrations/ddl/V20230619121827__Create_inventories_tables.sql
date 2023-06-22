create table if not exists inventories (
    id                      uuid    not null,
    number                  varchar not null,
    date                    date    not null,
    transshipment_point_id  uuid    not null,
    approval_status                 varchar,
    approval_status_timestamp       timestamp,
    last_change_timestamp           timestamp,

    constraint inventories_pk primary key (id),
    constraint inventories_transshipment_point_id_fk
        foreign key (transshipment_point_id) references route_nodes (id)
);

create table if not exists inventories_aud (
    id                          uuid    not null,
    rev                         integer not null,
    revtype                     smallint,
    number                      varchar,
    date                        date,
    transshipment_point_id      uuid,
    approval_status             varchar,
    approval_status_timestamp   timestamp,
    last_change_timestamp       timestamp,

    constraint inventories_aud_pk primary key (id, rev),
    constraint inventories_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);

create table if not exists inventory_positions (
    id                          uuid            not null,
    inventory_id                uuid            not null,
    number                      varchar         not null,
    material_id                 uuid            not null,
    refinery_id                 uuid            not null,
    sales_contract_id           uuid            not null,
    quantity                    numeric(16, 3)  not null,
    uom_id                      uuid            not null,
    shortage_indicator          boolean         not null,
    resource_owner_id           uuid            not null,
    deleted                     boolean         not null,

    constraint inventory_positions_pk primary key (id),
    constraint inventory_positions_inventory_id_fk
       foreign key (inventory_id) references inventories (id),
    constraint inventory_positions_material_id_fk
       foreign key (material_id) references material_technical_resources (id),
    constraint inventory_positions_refinery_id_fk
        foreign key (refinery_id) references counterparties (id),
    constraint inventory_positions_sales_contract_id_fk
        foreign key (sales_contract_id) references contracts (id),
    constraint inventory_positions_uom_id_fk
        foreign key (uom_id) references uoms (id),
    constraint inventory_positions_resource_owner_id_fk
        foreign key (resource_owner_id) references counterparties (id)
);

create table if not exists inventory_positions_aud (
    id                          uuid    not null,
    rev                         integer not null,
    revtype                     smallint,
    inventory_id                uuid,
    number                      varchar,
    material_id                 uuid,
    refinery_id                 uuid,
    sales_contract_id           uuid,
    quantity                    numeric(16, 3),
    uom_id                      uuid,
    shortage_indicator          boolean,
    resource_owner_id           uuid,
    deleted                     boolean,

    constraint inventory_positions_aud_pk primary key (id, rev),
    constraint inventory_positions_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);