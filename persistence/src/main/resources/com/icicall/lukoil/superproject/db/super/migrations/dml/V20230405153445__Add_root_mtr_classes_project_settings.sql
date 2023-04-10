insert into project_settings(type, name, value)
select 'ROOT_MTR_CLASS', 'PRODUCTS', '600000000000000'
where not exists(
    select 1 from project_settings f
        where f.type = 'ROOT_MTR_CLASS' and f.name = 'PRODUCTS' and f.value = '600000000000000');

insert into project_settings(type, name, value)
select 'ROOT_MTR_CLASS', 'SERVICES', '900000000000000'
where not exists(
    select 1 from project_settings f
        where f.type = 'ROOT_MTR_CLASS' and f.name = 'SERVICES' and f.value = '900000000000000');
