insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TRANSSHIPMENT_ACT_MIGRATION_CONFIG', 'MIGRATION_TRANSSHIPMENT_ACT_UPLOADS');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'transportLeg', 'transportLeg'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'operation', 'operation'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'shipmentCode', 'shipmentCode'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'routeTelegram', 'routeTelegram'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'transshipmentPointCode', 'transshipmentPointCode'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'shipmentConditionCode', 'shipmentConditionCode'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'uomCode', 'uomCode'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'waybillNumber', 'waybillNumber'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'vehicleNumber', 'vehicleNumber'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'shipmentAmount', 'shipmentAmount'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'shipmentDate', 'shipmentDate'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'drainActNumber', 'drainActNumber'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'drainAmount', 'drainAmount'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'drainActDate', 'drainActDate'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'loadingActNumber', 'loadingActNumber'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'loadingActDate', 'loadingActDate'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'customsCargoDeclaration', 'customsCargoDeclaration'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'destinationPortCode', 'destinationPortCode'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'materialCode', 'materialCode'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TRANSSHIPMENT_ACT_MIGRATION_CONFIG';
