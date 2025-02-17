update upload_configuration_values set value = 'ТТС_V', placement = 'COLUMNS'
   where key = 'shipmentConditionCode'
             and upload_configuration_id = (select id from upload_configurations where name = 'TRANSSHIPMENT_ACT_UPLOADS_RAILWAY_DISPATCH_COMMON_CONFIG');

update upload_configuration_values set value = 'ТТС_P', placement = 'COLUMNS'
where key = 'loadingShipmentConditionCode'
  and upload_configuration_id = (select id from upload_configurations where name = 'TRANSSHIPMENT_ACT_UPLOADS_RAILWAY_DISPATCH_COMMON_CONFIG');
