update workplace_settings_values
set value = replace(value, 'gtd', 'ccd')
where name = 'columnOrder';

update workplace_settings_values
set value = replace(value, 'gtd', 'ccd')
where name = 'columnVisibility';

update workplace_settings_values
set value = replace(value, 'gtdFilter', 'ccdFilter')
where name = 'filterOrder';
