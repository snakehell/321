update service_payments as sp set source_service_code = e.service_external_code
from (select p.id, d.external_code as service_external_code
      from service_payments p
          join material_technical_resources s on s.id = p.service_id
          join external_encoding_dictionaries d on d.dictionary_code = s.code
      where d.belonging = 'TN' and d.document_type = 'PRODUCT'
      ) e
where e.id = sp.id
