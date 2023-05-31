insert into transportation_order_statuses (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '1', 'Проект'
    where not exists(select * from transportation_order_statuses where code = '1');

insert into transportation_order_statuses (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '5', 'Исполняется'
where not exists(select * from transportation_order_statuses where code = '5');

insert into transportation_order_statuses (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '6', 'Выполнен'
where not exists(select * from transportation_order_statuses where code = '6');

insert into transportation_order_statuses (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '8', 'Отменен'
where not exists(select * from transportation_order_statuses where code = '8');

insert into transportation_order_statuses (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '10', 'Приостановлен'
where not exists(select * from transportation_order_statuses where code = '10');

insert into transportation_order_statuses (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '12', 'Удален'
where not exists(select * from transportation_order_statuses where code = '12');

insert into transportation_order_statuses (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '14', 'Закрыт по факту исполнения'
where not exists(select * from transportation_order_statuses where code = '14');

insert into transportation_order_statuses (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), '15', 'Исполнить в объеме'
where not exists(select * from transportation_order_statuses where code = '15');
