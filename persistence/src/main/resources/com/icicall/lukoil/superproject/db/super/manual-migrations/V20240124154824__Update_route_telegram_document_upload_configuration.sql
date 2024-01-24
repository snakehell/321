update upload_configuration_values set key = 'documentField'
    where key = 'text'
      and upload_configuration_id = (select c.id from upload_configurations c
                                                 where c.name = 'TN_ROUTE_TELEGRAM_DOCUMENTS_CONFIG');
