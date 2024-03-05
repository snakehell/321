with vals (key, value, placement, search_binding, required) as (
    values ('loadingAmountTotal', 'VES_TANK', 'COLUMNS', 'HEADER', false))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
    where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_COMMON_CONFIG';
