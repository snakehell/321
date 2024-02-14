insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '56537', '"LUKOIL ASIA PACIFIC PTE LTD"', 'COUNTERPARTY', '80291'
where not exists(select * from external_encoding_dictionaries where external_code = '56537' and belonging = 'TN' and document_type = 'COUNTERPARTY');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '67545', 'LITASCO MIDDLE EAST DMCC', 'COUNTERPARTY', '200870'
where not exists(select * from external_encoding_dictionaries where external_code = '67545' and belonging = 'TN' and document_type = 'COUNTERPARTY');
