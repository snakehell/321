INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '2', 'Стандарт'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '2');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '1', 'Жд транспорт'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '1');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '7', 'Водный транспорт'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '7');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '6', 'Трубопровод'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '6');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '4', 'Автотранспорт'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '4');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5', 'Резервуар'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '5');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '8', 'Авиа-транспорт'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '8');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '10', 'Мультимодальная'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '10');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '3', 'АЗС'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '3');

INSERT INTO shipment_conditions(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '9', 'Морской транспорт'
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '9');
