update transshipment_act_types set name = 'Акт приема' where name = 'Акт приема-передачи';
update transshipment_act_types set name = 'Акт приема-сдачи в трубу' where name = 'Акт приема-сдачи';

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Железнодорожная накладная', 'DISPATCH'
    where not exists(select * from transshipment_act_types where name = 'Железнодорожная накладная');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Накладная по резервуару', 'DISPATCH'
    where not exists(select * from transshipment_act_types where name = 'Накладная по резервуару');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Речная накладная', 'DISPATCH'
    where not exists(select * from transshipment_act_types where name = 'Речная накладная');

insert into transshipment_act_types (id, name, action_type)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Автодорожная накладная', 'DISPATCH'
    where not exists(select * from transshipment_act_types where name = 'Автодорожная накладная');
