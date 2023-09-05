update uoms set code = '2553' where code = 'ТА_';

insert into uoms(id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '2553', 'Тонна ASTM'
    where not exists(select * from uoms where code = '2553');
