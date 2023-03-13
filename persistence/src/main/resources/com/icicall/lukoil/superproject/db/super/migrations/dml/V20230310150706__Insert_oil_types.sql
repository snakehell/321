INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5601', 'СЫРАЯ НЕФТЬ(РОССИЙСКАЯ ЭКСПОРТНАЯ СМЕСЬ)'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5601');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5602', 'СИБИРСКАЯ ЛЕГКАЯ СЫРАЯ НЕФТЬ'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5602');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5603', 'КАЛИНИНГРАДСКАЯ СЫРАЯ НЕФТЬ'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5603');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5604', 'НЕФТЬ. ОБЩИЕ ТУ (ГОСТ Р 51858-2002)'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5604');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5605', 'СРЕДНЕ-ХУЛЫМСКАЯ НЕФТЬ'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5605');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5607', 'САНДИБИНСКАЯ НЕФТЬ'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5607');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5608', 'ЯРЕГСКАЯ НЕФТЬ'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5608');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5609', 'ЮЖНО-ХЫЛЬЧУЮСКАЯ СЫРАЯ НЕФТЬ'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5609');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5610', 'НЕФТЬ С М/Р ИМ. КОРЧАГИНА'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5610');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5611', 'НЕФТЬ С М/Р ИМ. ФИЛАНОВСКОГО'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5611');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5612', 'ВАРАНДЕЙСКАЯ СМЕСЬ'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5612');

INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5613', 'ВСТО'
WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5613');
