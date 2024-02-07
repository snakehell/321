insert into tanker_types (id, type_name, sub_type_nullable, sub_sub_type_nullable)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Bulkers', false, false
where not exists(select * from tanker_types where type_name = 'Bulkers');

insert into tanker_types (id, type_name, sub_type_nullable, sub_sub_type_nullable)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Chemical/Oil Products Tanker', true, true
where not exists(select * from tanker_types where type_name = 'Chemical/Oil Products Tanker');

insert into tanker_types (id, type_name, sub_type_nullable, sub_sub_type_nullable)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Container / Roro', false, false
where not exists(select * from tanker_types where type_name = 'Container / Roro');

insert into tanker_types (id, type_name, sub_type_nullable, sub_sub_type_nullable)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Miscellaneous', false, false
where not exists(select * from tanker_types where type_name = 'Miscellaneous');

insert into tanker_types (id, type_name, sub_type_nullable, sub_sub_type_nullable)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Tankers', true, false
where not exists(select * from tanker_types where type_name = 'Tankers');

insert into tanker_types (id, type_name, sub_type_nullable, sub_sub_type_nullable)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'ББС', true, false
where not exists(select * from tanker_types where type_name = 'ББС');

insert into tanker_types (id, type_name, sub_type_nullable, sub_sub_type_nullable)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Несамоходная наливная баржа', true, false
where not exists(select * from tanker_types where type_name = 'Несамоходная наливная баржа');
