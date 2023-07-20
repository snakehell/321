UPDATE shipment_conditions
SET visible = false
WHERE EXISTS(SELECT * FROM shipment_conditions WHERE code in ('2', '3', '8', '10'))
  AND code in ('2', '3', '8', '10');
