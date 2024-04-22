insert into project_settings(type, name, value)
select 'CARGO_TYPE', 'OIL_PRODUCT', '602021400000000'
    where not exists(select * from project_settings f where f.type = 'CARGO_TYPE'
        and f.name = 'OIL_PRODUCT' and f.value = '602021400000000');
