insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TN_PAYMENT_DOCUMENTS_CONFIG', 'TN_PAYMENT_DOCUMENT');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'orderId', 'ORDERID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'documentTypeId', 'TYPEDOCID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'text', 'DOCUMENT'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'createDate', 'CREADATE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'changeDate', 'MODIDATE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'paymentAssignmentCode', 'ZPCODE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'paymentAssignmentNumber', 'ZPPAYNUM'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'paymentAssignmentOrderNumber', 'ZPORDNUM'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TN_PAYMENT_DOCUMENTS_CONFIG';
