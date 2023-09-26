insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Коносамент', 'DISPATCH'
    where not exists(select * from transshipment_act_types where name = 'Коносамент');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Накладная', 'DISPATCH'
    where not exists(select * from transshipment_act_types where name = 'Накладная');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Акт приема-передачи', 'RECEIPT'
    where not exists(select * from transshipment_act_types where name = 'Акт приема-передачи');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Акт приема-сдачи', 'DISPATCH'
    where not exists(select * from transshipment_act_types where name = 'Акт приема-сдачи');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Прием на комиссию', 'COMMISSION_ACCEPTANCE'
    where not exists(select * from transshipment_act_types where name = 'Прием на комиссию');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Сторонний коносамент', 'DISPATCH'
    where not exists(select * from transshipment_act_types where name = 'Сторонний коносамент');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Акт слива', 'RECEIPT'
    where not exists(select * from transshipment_act_types where name = 'Акт слива');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Акт общей формы', 'RECEIPT'
    where not exists(select * from transshipment_act_types where name = 'Акт общей формы');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'УПД', 'RECEIPT'
    where not exists(select * from transshipment_act_types where name = 'УПД');
