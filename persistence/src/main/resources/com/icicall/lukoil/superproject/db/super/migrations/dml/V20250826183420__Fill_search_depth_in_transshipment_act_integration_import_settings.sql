update transshipment_act_integration_import_settings set previous_acts_search_depth = 2
                                                     where transport_type_code_filter = '1';

update transshipment_act_integration_import_settings set previous_acts_search_depth = 3
                                                     where transport_type_code_filter = '3';
