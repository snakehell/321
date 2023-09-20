update transshipment_act_volume_weight_recalc_params set string_value = '0' || to_char(value, 'FM999999999')
    where code = 'CONVERSION_TABLE_NUMBER';
