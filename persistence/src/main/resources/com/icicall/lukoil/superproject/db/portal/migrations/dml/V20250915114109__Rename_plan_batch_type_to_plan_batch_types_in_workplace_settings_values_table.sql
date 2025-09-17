update workplace_settings_values
set name = replace(name, 'planBatchTypeFilter', 'planBatchTypesFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.planBatches')
  and name = 'planBatchTypeFilter';

update workplace_settings_values
set value = replace(value, 'planBatchType', 'planBatchTypes')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.planBatches')
  and name in ('filterOrder', 'subtotalsVisibility');
