update upload_configuration_values as v set formats = 'yyyy-MM-dd'
from upload_configurations c
where v.upload_configuration_id = c.id
  and c.name = 'TN_ROUTE_TELEGRAM_RECEIPTS_CONFIG'
  and v.key = 'receiptActDate';
