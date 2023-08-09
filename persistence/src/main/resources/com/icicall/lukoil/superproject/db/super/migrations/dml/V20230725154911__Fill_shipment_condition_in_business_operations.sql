update business_operations
set shipment_condition_id = (select id from shipment_conditions where code = '6')
where code in ('201010', '301010', '302010', '102010', '102040', '501010');

update business_operations
set shipment_condition_id = (select id from shipment_conditions where code = '9')
where code in ('302020', '302030', '102050', '102020', '102030');

update business_operations
set shipment_condition_id = (select id from shipment_conditions where code = '1')
where code = '201020';

update business_operations
set shipment_condition_id = (select id from shipment_conditions where code = '7')
where code = '201030';

