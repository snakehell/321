alter table if exists transshipment_act_integration_import_settings
    drop constraint if exists transshipment_act_integration_import_settings_pk;

alter table if exists transshipment_act_integration_import_settings
    alter column acceptance_transport_number_required_filter drop not null;

alter table if exists transshipment_act_integration_import_settings
    add constraint transshipment_act_integration_import_settings_pk primary key
        (action_type, cargo_movement_type_keys_filter, subdivision_codes_filter, exporter_codes_filter, transport_type_code_filter);
