update transshipment_act_volume_weight_recalc_params param
set uom_id = (select u.id from uoms u where u.code = '41'),
    value = case when value > 1 then value / 1000 else 0 end
where param.code in ('DENSITY_15', 'DENSITY_20');

update transshipment_act_volume_weight_recalc_params_aud param
set uom_id = (select u.id from uoms u where u.code = '41'),
    value = case when value > 1 then value / 1000 else 0 end
where param.code in ('DENSITY_15', 'DENSITY_20');
