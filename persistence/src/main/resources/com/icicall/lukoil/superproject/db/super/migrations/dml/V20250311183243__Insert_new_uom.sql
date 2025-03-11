insert into uoms(id, code, name)
select gen_random_uuid(),
       '108',
       'Штука'
where not exists(select * from uoms where code = '108');
