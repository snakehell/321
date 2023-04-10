insert into project_settings(type, name, value)
select 'CARGO_TYPE', 'OIL_PRODUCT', '602010000000000'
where not exists(
    select 1 from project_settings f
        where f.type = 'CARGO_TYPE' and f.name = 'OIL_PRODUCT' and f.value = '602010000000000');

insert into project_settings(type, name, value)
select 'CARGO_TYPE', 'OIL', '602050200000000'
where not exists(
    select 1 from project_settings f
        where f.type = 'CARGO_TYPE' and f.name = 'OIL' and f.value = '602050200000000');

insert into project_settings(type, name, value)
select 'CARGO_TYPE', 'GAS_CONDENSATE', '602050100000000'
where not exists(
    select 1 from project_settings f
        where f.type = 'CARGO_TYPE' and f.name = 'GAS_CONDENSATE' and f.value = '602050100000000');
