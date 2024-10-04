insert into project_settings(type, name, value)
select 'CARGO_TYPE', 'OIL_PRODUCT', '602020600000000'
    where not exists(select 1 from project_settings f where f.type = 'CARGO_TYPE'
        and f.name = 'OIL_PRODUCT' and f.value = '602020600000000');
