INSERT INTO uoms(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '267', 'Баррель'
    WHERE NOT EXISTS(SELECT * FROM uoms WHERE code = '267');

INSERT INTO uoms(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '122', 'Тонна'
    WHERE NOT EXISTS(SELECT * FROM uoms WHERE code = '122');

INSERT INTO uoms(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '282', 'Тысяча кубических метров'
    WHERE NOT EXISTS(SELECT * FROM uoms WHERE code = '282');

INSERT INTO uoms(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '117', 'Килограмм'
    WHERE NOT EXISTS(SELECT * FROM uoms WHERE code = '117');
