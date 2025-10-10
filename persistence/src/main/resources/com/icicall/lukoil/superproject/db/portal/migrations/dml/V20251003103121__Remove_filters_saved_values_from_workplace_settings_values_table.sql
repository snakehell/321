update workplace_settings_values
set name = replace(name, 'portFilter', 'portsFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.portShipments')
  and name = 'portFilter';

update workplace_settings_values
set value = replace(value, 'portFilter', 'portsFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.portShipments')
  and name = 'filterOrder';
