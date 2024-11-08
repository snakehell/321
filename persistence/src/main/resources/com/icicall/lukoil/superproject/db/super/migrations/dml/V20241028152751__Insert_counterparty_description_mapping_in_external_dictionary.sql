insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '48306', 'ПАО "Славнефть-ЯНОС"', 'COUNTERPARTY', '22857'
    where not exists(select 1 from external_encoding_dictionaries where external_code = '48306' and belonging = 'TN' and document_type = 'COUNTERPARTY');
