update workplace_settings_values
set value = value || ',externalCode'
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.cargoMovement')
  and name = 'columnOrder'
  and value not like '%externalCode%';
