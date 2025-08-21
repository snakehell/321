update workplace_settings_values
set name = replace(name, 'unloadPointFilter', 'unloadPointsFilter')
where workplace_settings_id in (
        select id
        from workplace_settings
        where workplace_id in ('main.tankerloads', 'main.portShipments'))
    and name = 'unloadPointFilter';

update workplace_settings_values
set value = replace(value, 'unloadPointFilter', 'unloadPointsFilter')
where workplace_settings_id in (
        select id
        from workplace_settings
        where workplace_id in ('main.tankerloads', 'main.portShipments'))
    and name = 'filterOrder';
