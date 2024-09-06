update workplace_settings_values
set value = replace(value, ' ', '')
where name = 'cargoTypesFilter';
