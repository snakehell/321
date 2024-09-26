insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUAZO', 'Азов', 'ROUTE_NODE', '9127'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUAZO' and dictionary_code = '9127' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUARH', 'Архангельск', 'ROUTE_NODE', '9828'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUARH' and dictionary_code = '9828' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUASF', 'Астрахань', 'ROUTE_NODE', '9126'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUASF' and dictionary_code = '9126' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUBEM', 'Беломорск', 'ROUTE_NODE', '9796'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUBEM' and dictionary_code = '9796' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUVIT', 'Витино', 'ROUTE_NODE', '12834'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUVIT' and dictionary_code = '12834' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUVVO', 'Владивосток', 'ROUTE_NODE', '18614'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUVVO' and dictionary_code = '18614' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUVYP', 'Восточный', 'ROUTE_NODE', '16731'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUVYP' and dictionary_code = '16731' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUVYG', 'Выборг', 'ROUTE_NODE', '18604'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUVYG' and dictionary_code = '18604' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUVYS', 'Высоцк', 'ROUTE_NODE', '9320'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUVYS' and dictionary_code = '9320' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUDUD', 'Дудинка', 'ROUTE_NODE', '13026'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUDUD' and dictionary_code = '13026' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'YEYSK', 'Ейск', 'ROUTE_NODE', '9161'
    where not exists(select * from external_encoding_dictionaries where external_code = 'YEYSK' and dictionary_code = '9161' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUKZP', 'Кавказ', 'ROUTE_NODE', '19860'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUKZP' and dictionary_code = '19860' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUKZP', 'Кавказ', 'ROUTE_NODE', '9208'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUKZP' and dictionary_code = '9208' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUKGD', 'Калининград', 'ROUTE_NODE', '13540'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUKGD' and dictionary_code = '13540' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUKGD', 'Калининград', 'ROUTE_NODE', '9195'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUKGD' and dictionary_code = '9195' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUKGD', 'Калининград', 'ROUTE_NODE', '9116'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUKGD' and dictionary_code = '9116' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUKAN', 'Кандалакша', 'ROUTE_NODE', '9752'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUKAN' and dictionary_code = '9752' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUKOR', 'Корсаков', 'ROUTE_NODE', '16655'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUKOR' and dictionary_code = '16655' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUGDX', 'Магадан порт', 'ROUTE_NODE', '9203'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUGDX' and dictionary_code = '9203' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUMCX', 'Махачкала', 'ROUTE_NODE', '9172'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUMCX' and dictionary_code = '9172' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUMMK', 'Мурманск', 'ROUTE_NODE', '16266'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUMMK' and dictionary_code = '16266' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUMMK', 'Мурманск', 'ROUTE_NODE', '9304'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUMMK' and dictionary_code = '9304' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUMMK', 'Мурманск', 'ROUTE_NODE', '12832'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUMMK' and dictionary_code = '12832' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUNNM', 'Нарьян-Мар', 'ROUTE_NODE', '13298'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUNNM' and dictionary_code = '13298' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUNJK', 'Находка', 'ROUTE_NODE', '19738'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUNJK' and dictionary_code = '19738' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUNVS', 'Новороссийск', 'ROUTE_NODE', '13537'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUNVS' and dictionary_code = '13537' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUNVS', 'Новороссийск', 'ROUTE_NODE', '9135'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUNVS' and dictionary_code = '9135' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUNVS', 'Новороссийск', 'ROUTE_NODE', '19951'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUNVS' and dictionary_code = '19951' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUPKC', 'Петропавловск-Камчатск', 'ROUTE_NODE', '13296'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUPKC' and dictionary_code = '13296' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUKOZ', 'порт Козьмино', 'ROUTE_NODE', '16669'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUKOZ' and dictionary_code = '16669' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUOYA', 'порт Оля', 'ROUTE_NODE', '18776'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUOYA' and dictionary_code = '18776' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUPRI', 'Приморск', 'ROUTE_NODE', '9177'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUPRI' and dictionary_code = '9177' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUROV', 'Ростов-на-Дону', 'ROUTE_NODE', '18644'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUROV' and dictionary_code = '18644' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RULED', 'Санкт-Петербургский морской порт', 'ROUTE_NODE', '9145'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RULED' and dictionary_code = '9145' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RULED', 'Санкт-Петербургский морской порт', 'ROUTE_NODE', '16264'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RULED' and dictionary_code = '16264' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RULED', 'Санкт-Петербургский морской порт', 'ROUTE_NODE', '16460'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RULED' and dictionary_code = '16460' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RULED', 'Санкт-Петербургский морской порт', 'ROUTE_NODE', '16448'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RULED' and dictionary_code = '16448' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUTAG', 'Таганрог', 'ROUTE_NODE', '9182'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUTAG' and dictionary_code = '9182' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUTAM', 'Тамань', 'ROUTE_NODE', '18909'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUTAM' and dictionary_code = '18909' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUTMR', 'Темрюк', 'ROUTE_NODE', '16656'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUTMR' and dictionary_code = '16656' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUTUA', 'Туапсе', 'ROUTE_NODE', '18858'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUTUA' and dictionary_code = '18858' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'MINENERGO', 'RUTUA', 'Туапсе', 'ROUTE_NODE', '9184'
    where not exists(select * from external_encoding_dictionaries where external_code = 'RUTUA' and dictionary_code = '9184' and belonging = 'MINENERGO' and document_type = 'ROUTE_NODE');
