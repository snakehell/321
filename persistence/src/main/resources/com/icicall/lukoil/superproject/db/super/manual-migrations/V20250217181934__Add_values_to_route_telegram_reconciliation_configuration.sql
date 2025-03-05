insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), 'producer', 'НП_НПЗ', 'COLUMNS', 'HEADER', true, c.id
from upload_configurations c
    where c.name = 'TN_OIL_PRODUCT_ROUTE_TELEGRAM_RECONCILIATION_CONFIG';

insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), 'cargoType', 'OIL_PRODUCT', 'CONSTANT', 'HEADER', true, c.id
from upload_configurations c
    where c.name = 'TN_OIL_PRODUCT_ROUTE_TELEGRAM_RECONCILIATION_CONFIG';

insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), 'producer', 'Произ', 'COLUMNS', 'HEADER', true, c.id
from upload_configurations c
    where c.name = 'TN_OIL_ROUTE_TELEGRAM_RECONCILIATION_CONFIG';

insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), 'cargoType', 'OIL', 'CONSTANT', 'HEADER', true, c.id
from upload_configurations c
    where c.name = 'TN_OIL_ROUTE_TELEGRAM_RECONCILIATION_CONFIG';