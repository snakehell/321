insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), 'drainTillDate', 'ДатаЗатарки', 'COLUMNS', 'HEADER', true, c.id
from upload_configurations c
where c.name = 'BILL_OF_LADING_WITH_CONTAINERS_UPLOADS_CONFIG';
