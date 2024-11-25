create table if not exists cargo_flows_material_technical_resources (
    cargo_flow_id           uuid not null,
    material_id             uuid not null,

    constraint cargo_flows_material_technical_resources_pk primary key (cargo_flow_id, material_id),
    constraint cargo_flows_material_technical_resources_cargo_flow_id_fk foreign key (cargo_flow_id) references cargo_flows (id) on delete cascade,
    constraint cargo_flows_material_technical_resources_material_id_fk foreign key (material_id) references material_technical_resources (id)
);

create table if not exists cargo_flows_material_technical_resources_aud (
    rev                     integer not null,
    revtype                 smallint,
    cargo_flow_id           uuid not null,
    material_id             uuid not null,

    constraint cargo_flows_material_technical_resources_aud_pk primary key (cargo_flow_id, material_id, rev),
    constraint cargo_flows_material_technical_resources_aud_rev_fk foreign key (rev) references custom_revinfo (id)
);
