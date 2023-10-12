update contracts set division = case
        when division = 'GAS' then 'OIL_PRODUCT'
        when division = 'OIL_PRODUCT' then 'GAS'
    end
where division in ('OIL_PRODUCT', 'GAS') and type = 'SD';
