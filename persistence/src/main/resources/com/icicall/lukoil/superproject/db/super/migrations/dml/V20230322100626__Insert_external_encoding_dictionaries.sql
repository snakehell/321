insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '7', 'АО "Транснефть - Прикамье"', 'COUNTERPARTY', '1898'
where not exists(select * from external_encoding_dictionaries where external_code = '7');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '2', 'АО "Транснефть - Сибирь"', 'COUNTERPARTY', '1914'
where not exists(select * from external_encoding_dictionaries where external_code = '2');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '5', 'АО "Транснефть - Западная Сибирь"', 'COUNTERPARTY', '1007'
where not exists(select * from external_encoding_dictionaries where external_code = '5');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '1', 'АО "Транснефть - Верхняя Волга"', 'COUNTERPARTY', '335'
where not exists(select * from external_encoding_dictionaries where external_code = '1');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '10', 'АО "Транснефть - Дружба"', 'COUNTERPARTY', '1383'
where not exists(select * from external_encoding_dictionaries where external_code = '10');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '15', 'АО "Черномортранснефть"', 'COUNTERPARTY', '2422'
where not exists(select * from external_encoding_dictionaries where external_code = '15');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '3', 'АО "Транснефть - Приволга"', 'COUNTERPARTY', '1629'
where not exists(select * from external_encoding_dictionaries where external_code = '3');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '4', 'АО "Транснефть - Урал"', 'COUNTERPARTY', '2238'
where not exists(select * from external_encoding_dictionaries where external_code = '4');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '6', 'АО "Транснефть - Север"', 'COUNTERPARTY', '1895'
where not exists(select * from external_encoding_dictionaries where external_code = '6');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, ksss_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '17', 'ООО "Транснефть - Порт Приморск"', 'COUNTERPARTY', '7937'
where not exists(select * from external_encoding_dictionaries where external_code = '17');
