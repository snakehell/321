insert into business_operation_cargo_types(business_operation_id, cargo_type)
select id, 'OIL_PRODUCT' from business_operations where code = '301020';

insert into business_operation_cargo_types(business_operation_id, cargo_type)
select id, 'OIL_PRODUCT' from business_operations where code = '302040';
