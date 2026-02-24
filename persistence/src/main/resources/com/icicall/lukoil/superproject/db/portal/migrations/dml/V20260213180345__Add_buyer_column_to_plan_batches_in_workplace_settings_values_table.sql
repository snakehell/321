update workplace_settings_values
set value = case
                when value like '%salesContract,%' then replace(value, 'salesContract,', 'salesContract,buyer,')
                when value like '%salesContract' then value || ',buyer'
                else value
    end
where workplace_settings_id in (select id
                                from workplace_settings
                                where workplace_id = 'main.planBatches')
  and name = 'columnOrder';
