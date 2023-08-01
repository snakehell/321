insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'DT1', 'ДЕКЛАРАЦИЯ НА ТОВАРЫ СОБСТВЕННЫЙ ЭКСПОРТ'
where not exists(select * from custom_declaration_types where code = 'DT1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'DT2', 'ДЕКЛАРАЦИЯ НА ТОВАРЫ КОМИССИОННАЯ СХЕМА'
where not exists(select * from custom_declaration_types where code = 'DT2');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'FNL1', 'ПРИМЕР ПОСТОЯННОЙ ГРУЗОВОЙ ТАМОЖЕННОЙ ДЕКЛАРАЦИИ'
where not exists(select * from custom_declaration_types where code = 'FNL1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'KDT1','КОРРЕТИРОВКА ДЕКЛАРАЦИИ НА ТОВАРЫ СОБСТВЕННЫЙ ЭКСПОРТ'
where not exists(select * from custom_declaration_types where code = 'KDT1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'KDT2','КОРРЕТИРОВКА ДЕКЛАРАЦИИ НА ТОВАРЫ КОМИССИОННАЯ СХЕМА'
where not exists(select * from custom_declaration_types where code = 'KDT2');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'NDT1','НЕПОЛНАЯ ДЕКЛАРАЦИЯ НА ТОВАРЫ СОБСТВЕННЫЙ ЭКСПОРТ'
where not exists(select * from custom_declaration_types where code = 'NDT1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'NDT2','НЕПОЛНАЯ ДЕКЛАРАЦИЯ НА ТОВАРЫ КОМИССИОННАЯ СХЕМА'
where not exists(select * from custom_declaration_types where code = 'NDT2');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'OVD1','ОТОЗВАННАЯ ВРЕМЕННАЯ ТАМОЖЕННАЯ ДЕКЛАРАЦИЯ СОБСТВЕННЫЙ ЭКСП.'
where not exists(select * from custom_declaration_types where code = 'OVD1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'OVD2','ОТОЗВАННАЯ ВРЕМЕННАЯ ТАМОЖЕННАЯ ДЕКЛАРАЦИЯ КОМИССИОННАЯ СХЕМА'
where not exists(select * from custom_declaration_types where code = 'OVD2');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'PDZ1','ПОЛНАЯ ДЕКЛАРАЦИЯ,ПОДАННАЯ ПРИ ЗАВЕРШЕНИИ ПОСТАВОК ПО ОДНОЙ ВР.ДЕКЛАРАЦИИ СОБСТВ'
where not exists(select * from custom_declaration_types where code = 'PDZ1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'PDZ2','ПОЛНАЯ ДЕКЛАРАЦИЯ,ПОДАННАЯ ПРИ ЗАВЕРШЕНИИ ПОСТАВОК ПО ОДНОЙ ВР.ДЕКЛАРАЦИИ КОМИС.'
where not exists(select * from custom_declaration_types where code = 'PDZ2');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'PVD1','ПОЛНАЯ ДЕКЛАРАЦИЯ НА ТОВАРЫ СОБСТВЕННЫЙ ЭКСПОРТ'
where not exists(select * from custom_declaration_types where code = 'PVD1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'PVD2','ПОЛНАЯ ДЕКЛАРАЦИЯ НА ТОВАРЫ КОМИССИОННАЯ СХЕМА'
where not exists(select * from custom_declaration_types where code = 'PVD2');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'STF1','СТАТИСТИЧЕСКАЯ ФОРМА УЧЕТА ПЕРЕМЕЩЕНИЯ ТОВАРОВ СОБСТВЕННЫЙ ЭКСПОРТ'
where not exists(select * from custom_declaration_types where code = 'STF1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'STF2','СТАТИСТИЧЕСКАЯ ФОРМА УЧЕТА ПЕРЕМЕЩЕНИЯ ТОВАРОВ КОМИССИОННАЯ СХЕМА'
where not exists(select * from custom_declaration_types where code = 'STF2');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'TMP1','ПРИМЕР ВРЕМЕННОЙ ГРУЗОВОЙ ТАМОЖЕННОЙ ДЕКЛАРАЦИИ'
where not exists(select * from custom_declaration_types where code = 'TMP1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'TRD1','ТРАНЗИТНАЯ ДЕКЛАРАЦИЯ СОБСТВЕННЫЙ ЭКСПОРТ'
where not exists(select * from custom_declaration_types where code = 'TRD1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TRD2', 'ТРАНЗИТНАЯ ДЕКЛАРАЦИЯ КОМИССИОННАЯ СХЕМА'
where not exists(select * from custom_declaration_types where code = 'TRD2');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'VTD1','ВРЕМЕННАЯ ТАМОЖЕННАЯ ДЕКЛАРАЦИЯ СОБСТВЕННЫЙ ЭКСПОРТ'
where not exists(select * from custom_declaration_types where code = 'VTD1');

insert into custom_declaration_types (id, code, name)
select (md5(random()::text || clock_timestamp()::text)::uuid),'VTD2','ВРЕМЕННАЯ ТАМОЖЕННАЯ ДЕКЛАРАЦИЯ КОМИССИОННАЯ СХЕМА'
where not exists(select * from custom_declaration_types where code = 'VTD2');
