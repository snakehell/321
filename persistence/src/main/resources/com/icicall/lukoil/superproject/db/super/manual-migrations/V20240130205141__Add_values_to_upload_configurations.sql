with vals (id, key, value, placement, search_binding, required) as (
    values (gen_random_uuid(), 'shipmentConditionCode', '1', 'CONSTANT', 'HEADER', true),
           (gen_random_uuid(), 'drainShipmentConditionCode', '1', 'CONSTANT', 'HEADER', true),
           (gen_random_uuid(), 'loadingShipmentConditionCode', '11', 'CONSTANT', 'HEADER', true),
           (gen_random_uuid(), 'uomCode', '122', 'CONSTANT', 'HEADER', true))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select vals.id, vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
    where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_CONFIG';

with vals (id, key, value, placement, search_binding, required) as (
    values (gen_random_uuid(), 'shipmentConditionCode', '1', 'CONSTANT', 'HEADER', true),
           (gen_random_uuid(), 'drainShipmentConditionCode', '1', 'CONSTANT', 'HEADER', true),
           (gen_random_uuid(), 'uomCode', '122', 'CONSTANT', 'HEADER', true))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select vals.id, vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
    where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_RECEIPT_CONFIG';
