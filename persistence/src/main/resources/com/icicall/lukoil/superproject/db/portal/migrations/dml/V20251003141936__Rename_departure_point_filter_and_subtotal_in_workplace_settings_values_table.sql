update workplace_settings_values
set name = replace(name, 'departurePointFilter', 'departurePointsFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.planBatches')
  and name = 'departurePointFilter';

update workplace_settings_values
set value = replace(value, 'departurePoint', 'departurePoints')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.planBatches')
  and name in ('filterOrder', 'subtotalsVisibility');
