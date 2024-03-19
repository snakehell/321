create table if not exists cargo_flows_business_operations (
    cargo_flow_id           uuid not null,
    business_operation_id  uuid not null,

    constraint cargo_flows_business_operations_pk primary key (cargo_flow_id, business_operation_id),
    constraint cargo_flows_business_operations_cargo_flow_id_fk
        foreign key (cargo_flow_id) references cargo_flows (id) on delete cascade,
    constraint cargo_flows_business_operations_business_operation_id_fk
        foreign key (business_operation_id) references business_operations (id)
);

create table if not exists cargo_flows_business_operations_aud (
    rev                     integer not null,
    revtype                 smallint,
    cargo_flow_id            uuid    not null,
    business_operation_id   uuid    not null,

    constraint cargo_flows_business_operations_aud_pk primary key (cargo_flow_id, business_operation_id, rev),
    constraint cargo_flows_business_operations_rev_fk foreign key (rev) references custom_revinfo (id)
);
