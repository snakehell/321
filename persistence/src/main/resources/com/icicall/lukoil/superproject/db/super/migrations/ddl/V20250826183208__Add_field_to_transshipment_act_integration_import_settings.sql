alter table if exists transshipment_act_integration_import_settings
    add column if not exists previous_acts_search_depth integer default 0;
