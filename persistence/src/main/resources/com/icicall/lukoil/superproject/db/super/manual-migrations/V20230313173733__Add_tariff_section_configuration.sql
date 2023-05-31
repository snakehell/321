insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TN_TARIFF_SECTIONS_CONFIG', 'TN_TARIFF_SECTIONS');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'routeId', 'SUPPLYID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'route', 'SUPPLYNAME'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProviderId', 'AOMNID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProvider', 'AOMNNAME'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffSectionOrderNumber', 'TARIFNUM'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffSectionId', 'TARIFSECID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffSectionName', 'SECNAME'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceId', 'SERVICEID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceName', 'SERVNAME'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffSectionLength', 'SECLEN'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffSectionLossRate', 'SECLOST'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'startDate', 'BEGDATE'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TN_TARIFF_SECTIONS_CONFIG';
