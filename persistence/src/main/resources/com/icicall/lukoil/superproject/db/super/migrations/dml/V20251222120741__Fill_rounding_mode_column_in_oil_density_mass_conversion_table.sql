update oil_density_mass_conversion_tables
set rounding_mode = 'DOWN'
where code in ('1', '2');

update oil_density_mass_conversion_tables
set rounding_mode = 'HALF_UP'
where code = '3';
