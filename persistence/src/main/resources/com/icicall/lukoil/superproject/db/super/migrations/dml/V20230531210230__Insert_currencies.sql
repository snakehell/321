INSERT INTO currencies(id, code, name, full_name)
SELECT md5(random()::text || clock_timestamp()::text)::uuid, '142', 'RUB', 'Российский рубль'
WHERE NOT EXISTS(SELECT * FROM currencies WHERE code = '142');

INSERT INTO currencies(id, code, name, full_name)
SELECT md5(random()::text || clock_timestamp()::text)::uuid, '172', 'USD', 'Доллар США'
WHERE NOT EXISTS(SELECT * FROM currencies WHERE code = '172');

INSERT INTO currencies(id, code, name, full_name)
SELECT md5(random()::text || clock_timestamp()::text)::uuid, '55', 'EUR', 'Евро США'
WHERE NOT EXISTS(SELECT * FROM currencies WHERE code = '55');

INSERT INTO currencies(id, code, name, full_name)
SELECT md5(random()::text || clock_timestamp()::text)::uuid, '38', 'CNY', 'Юань'
WHERE NOT EXISTS(SELECT * FROM currencies WHERE code = '38');
