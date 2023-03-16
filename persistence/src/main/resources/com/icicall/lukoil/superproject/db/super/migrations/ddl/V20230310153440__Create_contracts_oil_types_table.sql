create table if not exists contracts_oil_types (
    contract_id uuid not null,
    oil_type_id uuid not null,

    constraint contracts_oil_types_pk primary key (contract_id, oil_type_id),
    constraint contracts_oil_types_contract_id_fk
        foreign key (contract_id) references contracts (id),
    constraint contracts_oil_types_oil_type_id_fk
        foreign key (oil_type_id) references oil_types (id)
);

create table if not exists contracts_oil_types_aud (
    rev         integer not null,
    revtype     smallint,
    contract_id uuid not null,
    oil_type_id uuid not null,

    constraint contracts_oil_types_aud_pk primary key (contract_id, oil_type_id, rev),
    constraint contracts_oil_types_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
