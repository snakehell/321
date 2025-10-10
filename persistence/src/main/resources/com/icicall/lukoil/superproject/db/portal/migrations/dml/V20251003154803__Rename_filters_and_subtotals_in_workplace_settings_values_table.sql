update workplace_settings_values
set name = replace(name, 'PointFilter', 'PointsFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.cargoMovement')
  and name in ('operationPointFilter', 'departurePointFilter', 'destinationPointFilter');

update workplace_settings_values
set value = replace(value, 'Point', 'Points')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.cargoMovement')
  and name in ('filterOrder', 'subtotalsVisibility');
