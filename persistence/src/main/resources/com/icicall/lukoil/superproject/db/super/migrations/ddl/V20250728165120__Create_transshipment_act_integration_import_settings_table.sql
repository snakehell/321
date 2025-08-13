create table if not exists transshipment_act_integration_import_settings (
    action_type                                 varchar not null,
    cargo_movement_type_keys_filter             varchar not null,
    acceptance_transport_number_required_filter boolean not null,
    subdivision_codes_filter                    varchar not null,
    exporter_codes_filter                       varchar not null,
    transport_type_code_filter                  varchar not null,
    shipment_condition_id                       uuid    not null,
    transport_hub_id                            uuid    not null,
    transshipment_point_id                      uuid,
    mapping_strategy                            varchar,

    constraint transshipment_act_integration_import_settings_pk
        primary key (action_type, cargo_movement_type_keys_filter, acceptance_transport_number_required_filter,
                     subdivision_codes_filter, exporter_codes_filter, transport_type_code_filter),
    constraint transsh_act_integration_import_settings_shipment_cond_id_fk
        foreign key (shipment_condition_id) references shipment_conditions (id),
    constraint transsh_act_integration_import_settings_transport_hub_id_fk
        foreign key (transport_hub_id) references transport_hubs (id),
    constraint transsh_act_integration_import_settings_transsh_point_id_fk
        foreign key (transshipment_point_id) references route_nodes (id)
);
