insert into upload_configurations(id, name, data_type, charset)
values (gen_random_uuid(), 'TRANSSHIPMENT_ACT_UPLOADS_ROSINSPEKTORAT_RECEIPT_CONFIG', 'TRANSSHIPMENT_ACT_UPLOADS', 'Cp866');

with vals (id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values (gen_random_uuid(), 'shipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'drainShipmentConditionCode', '1', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'uomCode', '122', 'CONSTANT', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'waybillNumber', 'CONOSAM', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'vehicleNumber', 'NOMVAG', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'shipmentDate', 'DATG', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'shipmentAmount', 'KOLG', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'drainAmount', 'KOLG_V', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'drainActNumber', 'OTCHET', 'COLUMNS', 'HEADER', true, null, null, null),
           (gen_random_uuid(), 'drainActDate', 'DATE_REC', 'COLUMNS', 'HEADER', true, null, null, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select vals.id, vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
    where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_ROSINSPEKTORAT_RECEIPT_CONFIG';
