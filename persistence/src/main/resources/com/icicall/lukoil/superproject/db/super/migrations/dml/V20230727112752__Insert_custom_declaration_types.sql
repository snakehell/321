insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'DT1', 'ДЕКЛАРАЦИЯ НА ТОВАРЫ СОБСТВЕННЫЙ ЭКСПОРТ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'DT2', 'ДЕКЛАРАЦИЯ НА ТОВАРЫ КОМИССИОННАЯ СХЕМА');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'FNL1', 'ПРИМЕР ПОСТОЯННОЙ ГРУЗОВОЙ ТАМОЖЕННОЙ ДЕКЛАРАЦИИ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'KDT1', 'КОРРЕТИРОВКА ДЕКЛАРАЦИИ НА ТОВАРЫ СОБСТВЕННЫЙ ЭКСПОРТ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'KDT2', 'КОРРЕТИРОВКА ДЕКЛАРАЦИИ НА ТОВАРЫ КОМИССИОННАЯ СХЕМА');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'NDT1', 'НЕПОЛНАЯ ДЕКЛАРАЦИЯ НА ТОВАРЫ СОБСТВЕННЫЙ ЭКСПОРТ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'NDT2', 'НЕПОЛНАЯ ДЕКЛАРАЦИЯ НА ТОВАРЫ КОМИССИОННАЯ СХЕМА');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'OVD1', 'ОТОЗВАННАЯ ВРЕМЕННАЯ ТАМОЖЕННАЯ ДЕКЛАРАЦИЯ СОБСТВЕННЫЙ ЭКСП.');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'OVD2', 'ОТОЗВАННАЯ ВРЕМЕННАЯ ТАМОЖЕННАЯ ДЕКЛАРАЦИЯ КОМИССИОННАЯ СХЕМА');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'PDZ1', 'ПОЛНАЯ ДЕКЛАРАЦИЯ,ПОДАННАЯ ПРИ ЗАВЕРШЕНИИ ПОСТАВОК ПО ОДНОЙ ВР.ДЕКЛАРАЦИИ СОБСТВ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'PDZ2', 'ПОЛНАЯ ДЕКЛАРАЦИЯ,ПОДАННАЯ ПРИ ЗАВЕРШЕНИИ ПОСТАВОК ПО ОДНОЙ ВР.ДЕКЛАРАЦИИ КОМИС.');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'PVD1', 'ПОЛНАЯ ДЕКЛАРАЦИЯ НА ТОВАРЫ СОБСТВЕННЫЙ ЭКСПОРТ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'PVD2', 'ПОЛНАЯ ДЕКЛАРАЦИЯ НА ТОВАРЫ КОМИССИОННАЯ СХЕМА');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'STF1', 'СТАТИСТИЧЕСКАЯ ФОРМА УЧЕТА ПЕРЕМЕЩЕНИЯ ТОВАРОВ СОБСТВЕННЫЙ ЭКСПОРТ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'STF2', 'СТАТИСТИЧЕСКАЯ ФОРМА УЧЕТА ПЕРЕМЕЩЕНИЯ ТОВАРОВ КОМИССИОННАЯ СХЕМА');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TMP1', 'ПРИМЕР ВРЕМЕННОЙ ГРУЗОВОЙ ТАМОЖЕННОЙ ДЕКЛАРАЦИИ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TRD1', 'ТРАНЗИТНАЯ ДЕКЛАРАЦИЯ СОБСТВЕННЫЙ ЭКСПОРТ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TRD2', 'ТРАНЗИТНАЯ ДЕКЛАРАЦИЯ КОМИССИОННАЯ СХЕМА');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'VTD1', 'ВРЕМЕННАЯ ТАМОЖЕННАЯ ДЕКЛАРАЦИЯ СОБСТВЕННЫЙ ЭКСПОРТ');

insert into custom_declaration_types (id, code, name)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'VTD2', 'ВРЕМЕННАЯ ТАМОЖЕННАЯ ДЕКЛАРАЦИЯ КОМИССИОННАЯ СХЕМА');
