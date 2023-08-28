insert into upload_configuration_values(id, key, value, upload_configuration_id)
select md5(random()::text || clock_timestamp()::text)::uuid, 'documentType', 'TYPEDOC', c.id from upload_configurations c
    where c.name = 'TN_PAYMENT_DOCUMENTS_CONFIG';

update upload_configuration_values set key = 'documentField'
    where key = 'text'
      and upload_configuration_id = (select c.id from upload_configurations c
                                                 where c.name = 'TN_PAYMENT_DOCUMENTS_CONFIG');
