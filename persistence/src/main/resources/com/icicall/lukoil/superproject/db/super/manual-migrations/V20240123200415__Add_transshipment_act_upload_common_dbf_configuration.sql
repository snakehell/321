insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_RECEIPT_CONFIG', 'TRANSSHIPMENT_ACT_UPLOADS');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'shipmentDate', 'DATG'),
           (md5(random()::text || clock_timestamp()::text)::uuid, 'drainAmount', 'KOLG'),
           (md5(random()::text || clock_timestamp()::text)::uuid, 'waybillNumber', 'CONOSAM'),
           (md5(random()::text || clock_timestamp()::text)::uuid, 'vehicleNumber', 'NOMVAG'),
           (md5(random()::text || clock_timestamp()::text)::uuid, 'drainActNumber', 'AKT'),
           (md5(random()::text || clock_timestamp()::text)::uuid, 'drainActDate', 'DATA KOLG'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_RECEIPT_CONFIG';
