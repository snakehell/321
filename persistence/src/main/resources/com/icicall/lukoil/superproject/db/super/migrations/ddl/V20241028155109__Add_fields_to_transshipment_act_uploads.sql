alter table if exists transshipment_act_uploads
    add column if not exists drain_till_date varchar,
    add column if not exists enabled_drain_act_updates varchar,
    add column if not exists enabled_loading_act_updates varchar,
    add column if not exists enabled_full_drain varchar;
