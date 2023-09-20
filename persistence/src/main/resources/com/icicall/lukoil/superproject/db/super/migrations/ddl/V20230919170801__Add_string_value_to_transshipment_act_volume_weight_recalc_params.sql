alter table if exists transshipment_act_volume_weight_recalc_params
    add column if not exists string_value varchar;

alter table if exists transshipment_act_volume_weight_recalc_params_aud
    add column if not exists string_value varchar;
