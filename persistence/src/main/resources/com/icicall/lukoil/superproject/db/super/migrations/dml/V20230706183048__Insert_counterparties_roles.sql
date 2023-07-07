INSERT INTO counterparty_roles(counterparty_id, role)
SELECT id, 'NGDO' FROM counterparties WHERE code IN ('1007', '1023', '4925', '1689', '964', '7875', '4909', '2201', '373');

INSERT INTO counterparty_roles(counterparty_id, role)
SELECT id, 'NPZ' FROM counterparties WHERE code IN ('198349', '1078', '160982');
