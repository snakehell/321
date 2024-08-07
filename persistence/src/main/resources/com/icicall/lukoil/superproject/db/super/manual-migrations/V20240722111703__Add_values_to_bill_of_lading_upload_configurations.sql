with vals (key, value, placement, search_binding, required) as (
    values ('drainActNumber', 'Приход', 'COLUMNS', 'HEADER', true),
           ('enabledDrainActUpdates', 'false', 'CONSTANT', 'HEADER', false),
           ('enabledLoadingActUpdates', 'false', 'CONSTANT', 'HEADER', false),
           ('enabledFullDrain', 'true', 'CONSTANT', 'HEADER', false))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
where c.name = 'BILL_OF_LADING_WITH_CONTAINERS_UPLOADS_CONFIG';
