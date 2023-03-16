INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '201010', 'Закупка сырья по трубе (без тр-ки)', 'Закупка нефти под процессинг по трубе.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '201010');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '201020', 'Закупка сырья по ЖД (без тр-ки)', 'Закупка нефти под процессинг по ЖД.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '201020');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '201030', 'Закупка сырья по реке (без тр-ки)', 'Закупка нефти под процессинг по реке'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '201030');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '302010', 'Продажа услуг по организации тр-ки на экспорт (труба)', 'Агентская транспортировка для Литаско на экспорт. Транспортировка по трубе'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '302010');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '302020', 'Продажа услуг по организации тр-ки на экспорт (труба->танкер)', 'Агентская транспортировка для Литаско на экспорт. Транспортировка по трубе с перевалкой в танкер.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '302020');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '302030', 'Продажа услуг по организации тр-ки на экспорт (труба->танкер, доставка до порта назначения)', 'Агентская транспортировка для Литаско на экспорт. Транспортировка по трубе, перевалка в танкер, доставка до порта назначения.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '302030');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '102040', 'Продажа комиссионной нефти на экспорт при сдаче в трубу (без тр-ки, прием на комиссию и реализация при сдаче в трубу)', 'Экспорт по трубке (НПС Комсомольская).'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '102040');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '102050', 'Продажа комиссионной нефти на экспорт при погрузке в танкер (без тр-ки, прием на комиссию и реализация в танкере)', 'Экспорт по морю (МПК Юрий Корчагин).'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '102050');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '301010', 'Продажа услуг по организации тр-ки на внутреннем рынке (труба)', 'Агентская транспортировка для НГДО по трубе под процессинг.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '301010');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '102010', 'Продажа комиссионной нефти на экспорт (с тр-кой по трубе, прием на комиссию на голове)', 'Транспортировка по трубе.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '102010');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '102020', 'Продажа комиссионной нефти на экспорт (с тр-кой труба->танкер, прием на комиссию на голове)', 'Транспортировка по трубе с перевалкой в танкер.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '102020');

INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '102030', 'Продажа комиссионной нефти на экспорт (с тр-кой труба->танкер, доставка до порта назначения, прием на комиссию на голове)', 'Транспортировка по трубе, перевалка в танкер, доставка до порта назначения.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '102030');
