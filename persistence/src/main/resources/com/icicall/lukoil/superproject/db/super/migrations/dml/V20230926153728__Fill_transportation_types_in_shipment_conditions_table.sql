update shipment_conditions
set transportation_type = 'RAILWAY'
where code = '1';

update shipment_conditions
set transportation_type = 'AUTO'
where code = '4';

update shipment_conditions
set transportation_type = 'PIPE'
where code = '6';

update shipment_conditions
set transportation_type = 'WATER'
where code in ('7', '9');

update shipment_conditions
set transportation_type = 'TANK'
where code = '5';
