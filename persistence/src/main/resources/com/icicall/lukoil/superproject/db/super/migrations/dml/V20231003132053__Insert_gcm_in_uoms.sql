INSERT INTO uoms(id, code, name)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '41', 'Грамм на кубический сантиметр'
WHERE NOT EXISTS(SELECT * FROM uoms WHERE code = '41');
