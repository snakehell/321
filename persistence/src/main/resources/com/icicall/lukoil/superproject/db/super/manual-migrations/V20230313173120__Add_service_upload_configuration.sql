insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TN_SERVICES_CONFIG', 'TN_SERVICE');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'orderId', 'ORDERID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'period', 'DATEPER'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProviderId', 'AOMNID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProvider', 'AOMNNAME'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProviderOrderNumber', 'AOMNORD'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceOrderNumber', 'SERVORD'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceTypeId', 'SERVTYPEID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceType', 'SERVTYPE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'input', 'INPUT'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'output', 'OUTPUT'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceLoss', 'LOST'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceLossRate', 'LOSTNORM'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TN_SERVICES_CONFIG';
