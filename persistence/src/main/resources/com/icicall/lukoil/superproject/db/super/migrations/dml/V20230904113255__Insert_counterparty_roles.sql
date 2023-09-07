INSERT INTO counterparty_roles(counterparty_id, role)
SELECT id, 'RESOURCE_OWNER' FROM counterparties WHERE code IN ('1071', '1007', '253743');
