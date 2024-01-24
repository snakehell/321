insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '1342', 'Топливо для реактивных двигателей ТС - 1 по ГОСТ 10227 - 86', 'PRODUCT', '1438485'
    where not exists(select * from external_encoding_dictionaries where external_code = '1342' and belonging = 'TN' and document_type = 'PRODUCT');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '1546', 'Автомобильный бензин экологического класса К5 марки АИ - 95 - К5 по ГОСТ 32513 - 2013', 'PRODUCT', '3253420'
    where not exists(select * from external_encoding_dictionaries where external_code = '1546' and belonging = 'TN' and document_type = 'PRODUCT');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '1561', 'Дизельное топливо ЕВРО, летнее, сорта С, экологического класса К5, марки ДТ - Л - К5 по ГОСТ 32511 - 2013', 'PRODUCT', '3251972'
    where not exists(select * from external_encoding_dictionaries where external_code = '1561' and belonging = 'TN' and document_type = 'PRODUCT');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '1562', 'Автомобильный бензин экологического класса К5 марки АИ - 92 - К5 по ГОСТ 32513 - 2013', 'PRODUCT', '3253418'
    where not exists(select * from external_encoding_dictionaries where external_code = '1562' and belonging = 'TN' and document_type = 'PRODUCT');
