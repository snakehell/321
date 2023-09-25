INSERT INTO oil_types(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '5614', 'НЕФТЬ С М/Р ИМ. ГРАЙФЕРА'
    WHERE NOT EXISTS(SELECT * FROM oil_types WHERE code = '5614');
