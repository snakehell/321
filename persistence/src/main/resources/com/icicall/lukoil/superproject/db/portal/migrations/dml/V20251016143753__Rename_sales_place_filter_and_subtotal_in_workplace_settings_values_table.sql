update workplace_settings_values
set name = replace(name, 'salesPlaceFilter', 'salesPlacesFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.planBatches')
  and name = 'salesPlaceFilter';

update workplace_settings_values
set value = replace(value, 'salesPlaceFilter', 'salesPlacesFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.planBatches')
  and name = 'filterOrder';

update workplace_settings_values
set value = replace(value, 'salesPlaceSubtotalId', 'salesPlacesSubtotalIds')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.planBatches')
  and name = 'subtotalsVisibility';
