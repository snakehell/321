insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), 'enabledDestinationPointCheck', 'true', 'CONSTANT', 'HEADER', false, c.id
from upload_configurations c
    where c.name = 'TRANSSHIPMENT_ACT_UPLOADS_RAILWAY_DISPATCH_COMMON_CONFIG';
