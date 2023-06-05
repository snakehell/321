insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TN_TARIFF_CATALOG_ITEMS_CONFIG', 'TN_TARIFF_CATALOG');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffId', 'TARIFFID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'startDate', 'BEGDATE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffName', 'TARIFFNAME'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'tariffValue', 'TARIFFVAL'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'typeCode', 'TARIFFCODE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProviderId', 'AOMNID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'serviceProvider', 'AOMNNAME'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'unitCode', 'TARUNITCOD'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'currencyId', 'CURRENCYID'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'currency', 'CURRENCY'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'changeSign', 'ISCHANGE'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'comment', 'TARIFFNAM2'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TN_TARIFF_CATALOG_ITEMS_CONFIG';
