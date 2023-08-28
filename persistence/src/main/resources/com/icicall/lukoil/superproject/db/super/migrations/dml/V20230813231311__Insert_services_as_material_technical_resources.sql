insert into material_technical_resources(id, code, name, full_name, english_name, material_class_code,
                                         regulatory_document, active, last_update_time)
select (md5(random()::text || clock_timestamp()::text)::uuid),
        '11553',
        'Трансп.Транснефтьпо России (руб)\Фрахт',
        'Услуги по транспортировке ОАО АК Транснефть по России (рубли)',
        'Трансп.Транснефтьпо России (руб)\Фрахт',
        '903010100000000',
        null,
        true,
        current_timestamp
where not exists(select * from material_technical_resources where code = '11553');

insert into material_technical_resources(id, code, name, full_name, english_name, material_class_code,
                                         regulatory_document, active, last_update_time)
select (md5(random()::text || clock_timestamp()::text)::uuid),
        '103746',
        'Перевалка и налив АК Транснефть',
        'Перевалка и налив АК Транснефть',
        'Перевалка и налив АК Транснефть',
        '918000000000000',
        null,
        true,
        current_timestamp
where not exists(select * from material_technical_resources where code = '103746');

insert into material_technical_resources(id, code, name, full_name, english_name, material_class_code,
                                         regulatory_document, active, last_update_time)
select (md5(random()::text || clock_timestamp()::text)::uuid),
        '9565',
        'Услуги АК Транснефть по сопред.госуд.',
        'Услуги по транспортировке ОАО АК Транснефтьпо сопредельным государствам',
        'Услуги АК Транснефть по сопред.госуд.',
        '903010100000000',
        null,
        true,
        current_timestamp
where not exists(select * from material_technical_resources where code = '9565');

insert into material_technical_resources(id, code, name, full_name, english_name, material_class_code,
                                         regulatory_document, active, last_update_time)
select (md5(random()::text || clock_timestamp()::text)::uuid),
        '10483',
        'Диспетчериз. при трансп-ке.(руб)/ Фрахт',
        'Диспетчериз. при трансп-ке.(руб)/ Фрахт',
        'Диспетчериз. при трансп-ке.(руб)/ Фрахт',
        '918000000000000',
        null,
        true,
        current_timestamp
where not exists(select * from material_technical_resources where code = '10483');

insert into material_technical_resources(id, code, name, full_name, english_name, material_class_code,
                                         regulatory_document, active, last_update_time)
select (md5(random()::text || clock_timestamp()::text)::uuid),
        '9472',
        'Агент вознагр за организ трансп нефти',
        'Агентское вознаграждение за организацию транспортировки нефти',
        'Агент вознагр за организ трансп нефти',
        '903020500000000',
        null,
        true,
        current_timestamp
where not exists(select * from material_technical_resources where code = '9472');

insert into material_technical_resources(id, code, name, full_name, english_name, material_class_code,
                                         regulatory_document, active, last_update_time)
select (md5(random()::text || clock_timestamp()::text)::uuid),
        '9599',
        'Сдача АК Транснефть нефти на НПЗ',
        'Услуги АК Транснефть по сдаче нефти на НПЗ',
        'Сдача АК Транснефть нефти на НПЗ',
        '903020300000000',
        null,
        true,
        current_timestamp
where not exists(select * from material_technical_resources where code = '9599');
