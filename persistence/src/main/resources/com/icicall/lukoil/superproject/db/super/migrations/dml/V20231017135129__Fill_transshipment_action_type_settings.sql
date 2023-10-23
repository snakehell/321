insert into transshipment_action_type_settings (id, action_type, operation, business_operation_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'DISPATCH', 'DISPATCH', null;

insert into transshipment_action_type_settings (id, action_type, operation, business_operation_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'RECEIPT', 'RECEIPT', null;

insert into transshipment_action_type_settings (id, action_type, operation, business_operation_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'COMMISSION_ACCEPTANCE', 'DISPATCH', null;

insert into transshipment_action_type_settings (id, action_type, operation, business_operation_id)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'DISPATCH', 'RECEIPT', id from business_operations where code = '102050';