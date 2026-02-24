update excel_exporter_configuration_values
set value = case
                when value = '' then 'buyer'
                else value || ',buyer'
    end
where excel_exporter_configuration_id in (select id
                                          from excel_exporter_configurations
                                          where workplace_id = 'main.planBatches')
  and name = 'excludedColumns';
