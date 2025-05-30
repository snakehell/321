insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), 'receiptActNumber', 'НП_Номер_акта', 'COLUMNS', 'HEADER', true, c.id
from upload_configurations c
    where c.name = 'TN_OIL_PRODUCT_ROUTE_TELEGRAM_RECONCILIATION_CONFIG';
