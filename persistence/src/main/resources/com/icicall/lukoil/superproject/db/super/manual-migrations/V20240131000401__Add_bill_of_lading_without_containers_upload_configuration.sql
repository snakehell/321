insert into upload_configurations(id, name, data_type, charset)
values (gen_random_uuid(), 'BILL_OF_LADING_WITHOUT_CONTAINERS_UPLOADS_CONFIG', 'TRANSSHIPMENT_ACT_UPLOADS', 'Cp866');

with vals (id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values (gen_random_uuid(), 'shipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'loadingShipmentConditionCode', '11', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'drainShipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'uomCode', '117', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'customsCargoDeclaration', '№ ТД', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'waybillNumber', '№ накладной', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'vehicleNumber', '№ вагона', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'loadingAmount', 'вес (кг)', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'loadingVehicleNumber', 'Судно:', 'ROWS', 'REGEXP', true, 'Судно:([\s|\w].+)К/C №([\s|\w].+)от([\s|\w].+)', 1, null),
           (gen_random_uuid(), 'loadingActNumber', 'К/C №', 'ROWS', 'REGEXP', true, 'Судно:([\s|\w].+)К/C №([\s|\w].+)от([\s|\w].+)', 2, null),
           (gen_random_uuid(), 'loadingActDate', 'К/C №', 'ROWS', 'REGEXP', true, 'Судно:([\s|\w].+)К/C №([\s|\w].+)от([\s|\w].+)', 3, null),
           (gen_random_uuid(), 'cargoManifestStampDate', 'К/C №', 'ROWS', 'REGEXP', true, 'Судно:([\s|\w].+)К/C №([\s|\w].+)от([\s|\w].+)', 3, null),
           (gen_random_uuid(), 'destinationPortCode', 'Порт назначения:', 'ROWS', 'REGEXP', true, 'Порт назначения:([\s|\w].+)Итого:([\s|\w].+)', 1, null),
           (gen_random_uuid(), 'loadingAmountTotal', 'Итого:', 'ROWS', 'REGEXP', true, 'Порт назначения:([\s|\w].+)Итого:([\s|\w].+)', 2, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats, upload_configuration_id)
select vals.id, vals.key, vals.value, vals.placement, vals.search_binding, vals.required, vals.regexp, vals.regexp_capturing_group, vals.formats, c.id
from vals, upload_configurations c
    where c.name = 'BILL_OF_LADING_WITHOUT_CONTAINERS_UPLOADS_CONFIG';
