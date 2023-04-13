INSERT INTO business_operations(id, code, name, description)
SELECT (md5(random()::text || clock_timestamp()::text)::uuid), '501010', 'Транспортировка собственной или товарной продукции переработки по трубе', 'Перемещение нефтепродуктов по трубе с целью последующей реализации на внутреннем рынке.'
WHERE NOT EXISTS(SELECT * FROM business_operations WHERE code = '501010');
