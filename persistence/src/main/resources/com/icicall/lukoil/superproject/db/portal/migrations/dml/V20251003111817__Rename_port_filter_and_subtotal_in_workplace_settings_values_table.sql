update workplace_settings_values
set name = replace(name, 'portFilter', 'portsFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.tankerloads')
  and name = 'portFilter';

update workplace_settings_values
set value = replace(value, 'port', 'ports')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.tankerloads')
  and name in ('filterOrder', 'subtotalsVisibility');
