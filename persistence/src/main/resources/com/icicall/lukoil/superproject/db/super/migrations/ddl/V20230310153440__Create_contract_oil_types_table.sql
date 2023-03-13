create table if not exists contract_oil_types (
    id          uuid not null,
    contract_id uuid not null,
    oil_type_id      uuid not null,

    constraint contract_oil_types_pk primary key (id),
    constraint contract_oil_types_contract_position_id_fk
        foreign key (contract_id) references contracts (id) on delete cascade,
    constraint contract_oil_types_oil_id_fk
        foreign key (oil_type_id) references oil_types (id)
);

create table if not exists contract_oil_types_aud (
    id          uuid    not null,
    rev         integer not null,
    revtype     smallint,
    contract_id uuid,
    oil_type_id uuid,

    constraint contract_oil_types_aud_pk primary key (id, rev),
    constraint contract_oil_types_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
