update upload_document_events as e set upload_configuration_id = f.upload_configuration_id
from (
         select u.id, uc.id as upload_configuration_id
         from upload_document_events u
                  join upload_configurations uc on u.data_type = uc.data_type
             and position(uc.name in u.description) > 0
         where u.data_type = 'TRANSSHIPMENT_ACT_UPLOADS'
           and u.source = 'MANUAL_LOAD'
           and u.upload_configuration_id is null
     ) f
where f.id = e.id
;
