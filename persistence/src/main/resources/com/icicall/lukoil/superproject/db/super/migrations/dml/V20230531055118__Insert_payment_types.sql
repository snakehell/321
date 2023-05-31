insert into payment_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '1', 'Предоплата'
    where not exists(select * from payment_types where code = '1');

insert into payment_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '2', 'Плановые платежи'
    where not exists(select * from payment_types where code = '2');
