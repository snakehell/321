create table if not exists inspectors_permissions (
    id                      uuid not null ,
    inspector_id            uuid not null ,
    port_id                 uuid not null,
    contract_id             uuid not null,
    producer_id             uuid not null,
    product_id              uuid,
    validity_period_since   date not null,
    validity_period_till    date,

    constraint inspectors_permissions_pk primary key (id),
    constraint inspectors_permissions_inspector_id_fk foreign key (inspector_id) references counterparties(id),
    constraint inspectors_permissions_port_id_fk foreign key (port_id) references route_nodes(id),
    constraint inspectors_permissions_contract_id_fk foreign key (contract_id) references contracts(id),
    constraint inspectors_permissions_producer_id_fk foreign key (producer_id) references counterparties(id),
    constraint inspectors_permissions_product_id_fk foreign key (product_id) references material_technical_resources(id)
);

create table if not exists inspectors_permissions_aud (
    id                      uuid    not null,
    rev                     integer not null,
    revtype                 smallint,
    inspector_id            uuid,
    port_id                 uuid,
    contract_id             uuid,
    producer_id             uuid,
    product_id              uuid,
    validity_period_since   date,
    validity_period_till    date,

    constraint inspectors_permissions_aud_pk primary key (id, rev),
    constraint inspectors_permissions_aud_rev_fk foreign key (rev) references custom_revinfo(id)
);
