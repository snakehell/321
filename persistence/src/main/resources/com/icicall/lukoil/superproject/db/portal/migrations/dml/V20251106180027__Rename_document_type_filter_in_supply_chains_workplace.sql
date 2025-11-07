update workplace_settings_values
set value = replace(value, 'documentTypeFilter', 'transshipmentActTypesFilter')
where workplace_settings_id in (
    select id
    from workplace_settings
    where workplace_id = 'main.supplyChains')
  and name = 'filterOrder';
