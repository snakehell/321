insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '0', 'Перекачка'
    where not exists(select * from service_types where code = '0');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '4', 'Перевалка'
    where not exists(select * from service_types where code = '4');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '5', 'Перевалка и налив в танкер'
    where not exists(select * from service_types where code = '5');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '6', 'Сдача на НПЗ'
    where not exists(select * from service_types where code = '6');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '13', 'Перекачка-Приморск'
    where not exists(select * from service_types where code = '13');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '14', 'Перевалка-Приморск'
    where not exists(select * from service_types where code = '14');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '27', 'Зарубежная перекачка'
    where not exists(select * from service_types where code = '27');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '32', 'Сдача'
    where not exists(select * from service_types where code = '32');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '34', 'Перевалка ПК Шесхарис'
    where not exists(select * from service_types where code = '34');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '36', 'Учетная'
    where not exists(select * from service_types where code = '36');

insert into service_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '38', 'Налив нефти'
    where not exists(select * from service_types where code = '38');
