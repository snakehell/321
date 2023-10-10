update shipment_conditions set code = '11' where code = '9';

INSERT INTO shipment_conditions(id, code, name, visible)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '9', 'Экспресс-почта', false
    WHERE NOT EXISTS(SELECT * FROM shipment_conditions WHERE code = '9');
