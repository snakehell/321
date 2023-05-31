insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TN_ROUTE_TELEGRAM_DOCUMENTS_CONFIG', 'TN_MPDOC');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'orderId', 'ORDERID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'documentTypeId', 'TYPEDOCID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'documentType', 'TYPEDOC'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'text', 'DOCUMENT'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'createDate', 'CREADATE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'changeDate', 'MODIDATE'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TN_ROUTE_TELEGRAM_DOCUMENTS_CONFIG';
