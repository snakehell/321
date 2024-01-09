insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_CONFIG', 'TRANSSHIPMENT_ACT_UPLOADS');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'waybillNumber', 'CONOSAM'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'vehicleNumber', 'NOMVAG'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'shipmentAmount', 'KOLG'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'shipmentDate', 'DATG'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'drainActNumber', 'AKT_NUM'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'drainAmount', 'KOLG_V'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'drainActDate', 'DATE_REC'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'loadingVehicleNumber', 'TANKER'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'loadingAmount', 'KOLG_REC'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'loadingAmountTotal', 'VES_TANK'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'loadingActDate', 'TDOC'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'loadingInstruction', 'PORUC'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'loadingInstructionDate', 'DATE_PORUC'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'customsCargoDeclaration', 'GTD'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'destinationPortCode', 'NAZN'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'materialCode', 'MATNRKSSS'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'resourceOwnerCode', 'RESKSSS'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_CONFIG';
