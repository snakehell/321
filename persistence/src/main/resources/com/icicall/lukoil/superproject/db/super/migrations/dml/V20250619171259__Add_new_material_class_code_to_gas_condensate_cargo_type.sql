insert into project_settings(type, name, value)
select 'CARGO_TYPE', 'GAS_CONDENSATE', '619010000000000'
where not exists(
    select 1 from project_settings f
    where f.type = 'CARGO_TYPE' and f.name = 'GAS_CONDENSATE' and f.value = '619010000000000');
