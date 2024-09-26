insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', '20', 'Железнодорожный транспорт', 'SHIPMENT_CONDITION', '1'
    where not exists(select * from external_encoding_dictionaries where external_code = '20' and belonging = 'MINENERGO' and document_type = 'SHIPMENT_CONDITION' and dictionary_code = '1');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', '30', 'Автодорожный транспорт', 'SHIPMENT_CONDITION', '4'
    where not exists(select * from external_encoding_dictionaries where external_code = '30' and belonging = 'MINENERGO' and document_type = 'SHIPMENT_CONDITION' and dictionary_code = '4');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', '71', 'Трубопроводный транспорт', 'SHIPMENT_CONDITION', '6'
    where not exists(select * from external_encoding_dictionaries where external_code = '71' and belonging = 'MINENERGO' and document_type = 'SHIPMENT_CONDITION' and dictionary_code = '6');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', '80', 'Внутренний водный транспорт', 'SHIPMENT_CONDITION', '7'
    where not exists(select * from external_encoding_dictionaries where external_code = '80' and belonging = 'MINENERGO' and document_type = 'SHIPMENT_CONDITION' and dictionary_code = '7');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', '99', 'Прочие', 'SHIPMENT_CONDITION', '5'
    where not exists(select * from external_encoding_dictionaries where external_code = '99' and belonging = 'MINENERGO' and document_type = 'SHIPMENT_CONDITION' and dictionary_code = '5');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', '10', 'Морской/речной транспорт', 'SHIPMENT_CONDITION', '11'
    where not exists(select * from external_encoding_dictionaries where external_code = '10' and belonging = 'MINENERGO' and document_type = 'SHIPMENT_CONDITION' and dictionary_code = '11');
