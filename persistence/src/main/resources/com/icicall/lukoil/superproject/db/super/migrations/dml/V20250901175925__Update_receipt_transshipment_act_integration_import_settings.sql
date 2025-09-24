update transshipment_act_integration_import_settings
    set cargo_movement_type_keys_filter = '{"main" : {"code" : "LOADING_ON_STORAGE", "acceptanceTransportNumberRequired" : true}}'
    where action_type = 'RECEIPT' and subdivision_codes_filter = '2165466';
