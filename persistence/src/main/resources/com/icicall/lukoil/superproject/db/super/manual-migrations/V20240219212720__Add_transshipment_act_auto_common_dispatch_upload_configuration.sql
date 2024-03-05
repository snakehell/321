insert into upload_configurations(id, name, data_type, charset)
values (gen_random_uuid(), 'TRANSSHIPMENT_ACT_UPLOADS_AUTO_DISPATCH_COMMON_CONFIG', 'TRANSSHIPMENT_ACT_UPLOADS', 'Cp866');

with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values ('shipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           ('drainShipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           ('loadingShipmentConditionCode', '4', 'CONSTANT', 'HEADER', true, null, null, null),
           ('uomCode', '122', 'CONSTANT', 'HEADER', true, null, null, null),
           ('enabledFifo', 'true', 'CONSTANT', 'HEADER', true, null, null, null),
           ('transshipmentPointCode', '19952', 'CONSTANT', 'HEADER', true, null, null, null),
           ('customsCargoDeclaration', '№ ДТ', 'COLUMNS', 'HEADER', true, null, null, null),
           ('loadingAmount', 'Кол-во тонн', 'COLUMNS', 'HEADER', true, null, null, null),
           ('loadingActNumber', 'Номер CMR', 'COLUMNS', 'HEADER', true, null, null, null),
           ('loadingActDate', 'Дата CMR', 'COLUMNS', 'HEADER', true, null, null, null),
           ('loadingVehicleNumber', 'Регистрационный номер   тягач/прицеп', 'COLUMNS', 'HEADER', true, null, null, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
    where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_AUTO_DISPATCH_COMMON_CONFIG';
