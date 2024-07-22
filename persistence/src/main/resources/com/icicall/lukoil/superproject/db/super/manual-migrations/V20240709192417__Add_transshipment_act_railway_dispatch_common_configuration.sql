insert into upload_configurations(id, name, data_type, charset)
values (gen_random_uuid(), 'TRANSSHIPMENT_ACT_UPLOADS_RAILWAY_DISPATCH_COMMON_CONFIG', 'TRANSSHIPMENT_ACT_UPLOADS', 'Cp866');

with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values ('enabledFifo', 'false', 'CONSTANT', 'HEADER', true, null, null, null),
           ('uomCode', '117', 'CONSTANT', 'HEADER', true, null, null, null),
           ('shipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           ('loadingShipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           ('shipmentDate', 'DATG', 'COLUMNS', 'HEADER', true, null, null, null),
           ('waybillNumber', 'CONOSAM', 'COLUMNS', 'HEADER', true, null, null, null),
           ('vehicleNumber', 'NOMVAG', 'COLUMNS', 'HEADER', true, null, null, null),
           ('shipmentAmount', 'KOLG', 'COLUMNS', 'HEADER', true, null, null, null),
           ('loadingAmount', 'KOLG_REC', 'COLUMNS', 'HEADER', true, null, null, null),
           ('loadingActDate', 'TDOC', 'COLUMNS', 'HEADER', true, null, null, null),
           ('loadingVehicleNumber', 'TANKER', 'COLUMNS', 'HEADER', true, null, null, null),
           ('drainActNumber', 'AKT_NUM', 'COLUMNS', 'HEADER', true, null, null, null),
           ('drainActDate', 'DATE_REC', 'COLUMNS', 'HEADER', true, null, null, null),
           ('drainAmount', 'KOLG_V', 'COLUMNS', 'HEADER', true, null, null, null),
           ('loadingActNumber', 'NCONOSAM', 'COLUMNS', 'HEADER', true, null, null, null),
           ('customsCargoDeclaration', 'GTD', 'COLUMNS', 'HEADER', true, null, null, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_RAILWAY_DISPATCH_COMMON_CONFIG';
