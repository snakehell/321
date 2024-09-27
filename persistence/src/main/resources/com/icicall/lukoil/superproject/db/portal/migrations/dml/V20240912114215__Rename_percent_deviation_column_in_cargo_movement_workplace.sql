update workplace_settings_values
set value = replace(value, 'percentDeviation', 'drainDeviationPercent')
where name = 'columnOrder';

update workplace_settings_values
set value = replace(value, 'percentDeviation', 'drainDeviationPercent')
where name = 'columnVisibility';
