insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Dry Bulk', true, (select id from tanker_types where type_name = 'Bulkers')
where not exists(select * from tanker_sub_types where sub_type_name = 'Dry Bulk');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'General Cargo', true, (select id from tanker_types where type_name = 'Bulkers')
where not exists(select * from tanker_sub_types where sub_type_name = 'General Cargo');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Other Dry', true, (select id from tanker_types where type_name = 'Bulkers')
where not exists(select * from tanker_sub_types where sub_type_name = 'Other Dry');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Containers', true, (select id from tanker_types where type_name = 'Container / Roro')
where not exists(select * from tanker_sub_types where sub_type_name = 'Containers');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Reefers', true, (select id from tanker_types where type_name = 'Container / Roro')
where not exists(select * from tanker_sub_types where sub_type_name = 'Reefers');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Ro-Ros', true, (select id from tanker_types where type_name = 'Container / Roro')
where not exists(select * from tanker_sub_types where sub_type_name = 'Ro-Ros');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Fishing Vessels', true, (select id from tanker_types where type_name = 'Miscellaneous')
where not exists(select * from tanker_sub_types where sub_type_name = 'Fishing Vessels');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Offshore', true, (select id from tanker_types where type_name = 'Miscellaneous')
where not exists(select * from tanker_sub_types where sub_type_name = 'Offshore');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Other Miscellaneous', true, (select id from tanker_types where type_name = 'Miscellaneous')
where not exists(select * from tanker_sub_types where sub_type_name = 'Other Miscellaneous');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Service', true, (select id from tanker_types where type_name = 'Miscellaneous')
where not exists(select * from tanker_sub_types where sub_type_name = 'Service');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Specialized Carriers', false, (select id from tanker_types where type_name = 'Miscellaneous')
where not exists(select * from tanker_sub_types where sub_type_name = 'Specialized Carriers');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Tugs', false, (select id from tanker_types where type_name = 'Miscellaneous')
where not exists(select * from tanker_sub_types where sub_type_name = 'Tugs');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Chemical Tankers', false, (select id from tanker_types where type_name = 'Tankers')
where not exists(select * from tanker_sub_types where sub_type_name = 'Chemical Tankers');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'LNG', false, (select id from tanker_types where type_name = 'Tankers')
where not exists(select * from tanker_sub_types where sub_type_name = 'LNG');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'LPG Tankers', true, (select id from tanker_types where type_name = 'Tankers')
where not exists(select * from tanker_sub_types where sub_type_name = 'LPG Tankers');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Oil Tankers', false, (select id from tanker_types where type_name = 'Tankers')
where not exists(select * from tanker_sub_types where sub_type_name = 'Oil Tankers');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Oil Products Tanker', false, (select id from tanker_types where type_name = 'Tankers')
where not exists(select * from tanker_sub_types where sub_type_name = 'Oil Products Tanker');

insert into tanker_sub_types (id, sub_type_name, sub_sub_type_nullable, type_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'Other Tankers', true, (select id from tanker_types where type_name = 'Tankers')
where not exists(select * from tanker_sub_types where sub_type_name = 'Other Tankers');
