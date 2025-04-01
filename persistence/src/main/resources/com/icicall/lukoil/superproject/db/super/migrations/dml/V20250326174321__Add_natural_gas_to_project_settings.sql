insert into project_settings(type, name, value)
select 'CARGO_TYPE', 'NATURAL_GAS', '602040000000000'
    where not exists(
    select 1 from project_settings f
        where f.type = 'CARGO_TYPE' and f.name = 'NATURAL_GAS' and f.value = '602040000000000');
