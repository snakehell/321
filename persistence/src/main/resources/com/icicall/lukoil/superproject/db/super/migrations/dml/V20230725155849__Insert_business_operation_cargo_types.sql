insert into business_operation_cargo_types(business_operation_id, cargo_type)
select id, 'OIL' from business_operations where code in
    ('102010', '102020', '102030', '102040', '102050', '301010', '302010', '302020', '302030', '201010', '201020', '201030');

insert into business_operation_cargo_types(business_operation_id, cargo_type)
select id, 'GAS_CONDENSATE' from business_operations where code in ('201010', '201020', '201030');

insert into business_operation_cargo_types(business_operation_id, cargo_type)
select id, 'OIL_PRODUCT' from business_operations where code = '501010';
