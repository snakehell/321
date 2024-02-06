insert into upload_configurations(id, name, data_type, charset)
values (gen_random_uuid(), 'BILL_OF_LADING_WITH_CONTAINERS_UPLOADS_CONFIG', 'TRANSSHIPMENT_ACT_UPLOADS', 'Cp866');

with vals (id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values (gen_random_uuid(), 'shipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'drainShipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'loadingShipmentConditionCode', '11', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'uomCode', '117', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'drainActDate', 'ДатаЗатарки', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'vehicleNumber', 'Приход', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'loadingContainerNumber', 'Уход', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'customsCargoDeclaration', 'ГТД', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'loadingAmount', 'Нетто', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'loadingVehicleNumber', 'Отгружено на танкер:', 'ROWS', 'REGEXP', true, 'Отгружено на танкер:([\s|\w].+)', 1, null),
           (gen_random_uuid(), 'loadingActNumber', 'Коносамент :', 'ROWS', 'REGEXP', true, 'Коносамент :([\s|\w].+)от([\s|\w].+)', 1, null),
           (gen_random_uuid(), 'loadingActDate', 'Коносамент :', 'ROWS', 'REGEXP', true, 'Коносамент :([\s|\w].+)от([\s|\w].+)', 2, null),
           (gen_random_uuid(), 'cargoManifestStampDate', 'Дата карго-манифеста:', 'ROWS', 'REGEXP', true, 'Дата карго-манифеста:([\s|\w].+)', 1, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats, upload_configuration_id)
select vals.id, vals.key, vals.value, vals.placement, vals.search_binding, vals.required, vals.regexp, vals.regexp_capturing_group, vals.formats, c.id
from vals, upload_configurations c
    where c.name = 'BILL_OF_LADING_WITH_CONTAINERS_UPLOADS_CONFIG';
