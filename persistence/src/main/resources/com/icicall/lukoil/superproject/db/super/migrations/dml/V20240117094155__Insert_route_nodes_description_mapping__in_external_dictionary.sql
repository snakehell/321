insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20390', 'ПСП "Ефимовка" (СИКН № 251)', 'ROUTE_NODE', '8772'
    where not exists(select * from external_encoding_dictionaries where external_code = '20390' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20423', 'ПСП "Чернушка" (СИКН № 380)', 'ROUTE_NODE', '9308'
    where not exists(select * from external_encoding_dictionaries where external_code = '20423' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20426', 'ПСП "117 км" (СИКН № 552)', 'ROUTE_NODE', '8940'
    where not exists(select * from external_encoding_dictionaries where external_code = '20426' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20436', 'ПСП "Уса" (СИКН № 391)', 'ROUTE_NODE', '8872'
    where not exists(select * from external_encoding_dictionaries where external_code = '20436' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20439', 'ПСП "Ухта" (СИКН № 628)', 'ROUTE_NODE', '18983'
    where not exists(select * from external_encoding_dictionaries where external_code = '20439' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20456', 'ПСП "Оса" (СИКН № 276)', 'ROUTE_NODE', '8744'
    where not exists(select * from external_encoding_dictionaries where external_code = '20456' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20462', 'ПСП "Ножовка" (СИКН № 268)', 'ROUTE_NODE', '8864'
    where not exists(select * from external_encoding_dictionaries where external_code = '20462' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20464', 'ПСП "Каменный Лог" (СИКН №274)', 'ROUTE_NODE', '9236'
    where not exists(select * from external_encoding_dictionaries where external_code = '20464' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20558', 'ПСП "Урьевские" (СИКН № 520)', 'ROUTE_NODE', '8792'
    where not exists(select * from external_encoding_dictionaries where external_code = '20558' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20559', 'ПСП "Повховская" (СИКН № 551)', 'ROUTE_NODE', '9041'
    where not exists(select * from external_encoding_dictionaries where external_code = '20559' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20560', 'ПСП "Покачи" (СИКН № 542)', 'ROUTE_NODE', '9214'
    where not exists(select * from external_encoding_dictionaries where external_code = '20560' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20562-1', 'ПСП Красноленинск (СИКН № 807)', 'ROUTE_NODE', '12837'
    where not exists(select * from external_encoding_dictionaries where external_code = '20562-1' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20562-2', 'ПСП "Красноленинск" СИКН №592', 'ROUTE_NODE', '8884'
    where not exists(select * from external_encoding_dictionaries where external_code = '20562-2' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20563', 'ПСП "Шаим" (СИКН № 570)', 'ROUTE_NODE', '8885'
    where not exists(select * from external_encoding_dictionaries where external_code = '20563' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20564', 'ПСП "Пур-пе" (СИКН № 581)', 'ROUTE_NODE', '8939'
    where not exists(select * from external_encoding_dictionaries where external_code = '20564' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20565', 'ПСП "Тарасовская" (СИКН № 804)', 'ROUTE_NODE', '12815'
    where not exists(select * from external_encoding_dictionaries where external_code = '20565' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20571', 'ПСП "Южный Ягун" (СИКН № 800)', 'ROUTE_NODE', '9049'
    where not exists(select * from external_encoding_dictionaries where external_code = '20571' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20574', 'ПСП "Апрельская" (СИКН № 545)', 'ROUTE_NODE', '8886'
    where not exists(select * from external_encoding_dictionaries where external_code = '20574' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '20575', 'ПСП "Ватьеган" (СИКН № 543)', 'ROUTE_NODE', '9225'
    where not exists(select * from external_encoding_dictionaries where external_code = '20575' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '21364', 'ПСП "Михайловка" (СИКН № 240)', 'ROUTE_NODE', '9056'
    where not exists(select * from external_encoding_dictionaries where external_code = '21364' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '22290', 'ПСП "Чикшино" (СИКН № 822)', 'ROUTE_NODE', '9101'
    where not exists(select * from external_encoding_dictionaries where external_code = '22290' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '24034', 'НПС "Северокамск" (СИКН № 823)', 'ROUTE_NODE', '9250'
    where not exists(select * from external_encoding_dictionaries where external_code = '24034' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '24690', 'ПСП "Луговое" (СИКН № 241)', 'ROUTE_NODE', '9216'
    where not exists(select * from external_encoding_dictionaries where external_code = '24690' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '29492-1', 'ПСП "Самара (пр.)" (СИКН №618)', 'ROUTE_NODE', '16662'
    where not exists(select * from external_encoding_dictionaries where external_code = '29492-1' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '29492-2', 'ПСП "Самара (пр.)" (СИКН №627)', 'ROUTE_NODE', '16663'
    where not exists(select * from external_encoding_dictionaries where external_code = '29492-2' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '37512', 'ПСП "Заполярье" (СИКН № 1507)', 'ROUTE_NODE', '12815'
    where not exists(select * from external_encoding_dictionaries where external_code = '37512' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '40518', 'ПСП "Волгоград"', 'ROUTE_NODE', '10614'
    where not exists(select * from external_encoding_dictionaries where external_code = '40518' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '40534', 'ПСП "Кстово"', 'ROUTE_NODE', '19431'
    where not exists(select * from external_encoding_dictionaries where external_code = '40534' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '40538', 'ПСП "Андреевка - НП"', 'ROUTE_NODE', '19950'
    where not exists(select * from external_encoding_dictionaries where external_code = '40538' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '40542', 'Станция "Тингута" (прием из железнодорожных цистерн на ПСП "ГПС "Тингута")', 'ROUTE_NODE', '19086'
    where not exists(select * from external_encoding_dictionaries where external_code = '40542' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '40562', 'Станция "Шелухово" (прием из железнодорожных цистерн на ПСП "ГПС "Шилово - 3")', 'ROUTE_NODE', '18928'
    where not exists(select * from external_encoding_dictionaries where external_code = '40562' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '147', 'Венгрия', 'ROUTE_NODE', '8929'
    where not exists(select * from external_encoding_dictionaries where external_code = '147' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65281', 'Порт "Новороссийск"', 'ROUTE_NODE', '18854'
    where not exists(select * from external_encoding_dictionaries where external_code = '65281' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65282', 'Порт "Приморск"', 'ROUTE_NODE', '13383'
    where not exists(select * from external_encoding_dictionaries where external_code = '65282' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '124', 'ООО "ЛУКОЙЛ-Волгограднефтепереработка"', 'ROUTE_NODE', '8774'
    where not exists(select * from external_encoding_dictionaries where external_code = '124' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '128', 'ООО "ЛУКОЙЛ-Пермнефтеоргсинтез"', 'ROUTE_NODE', '9315'
    where not exists(select * from external_encoding_dictionaries where external_code = '128' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '41359', 'Кедровое', 'ROUTE_NODE', '9050'
    where not exists(select * from external_encoding_dictionaries where external_code = '41359' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '185', 'Словакия', 'ROUTE_NODE', '8926'
    where not exists(select * from external_encoding_dictionaries where external_code = '185' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '129', 'ООО "ЛУКОЙЛ-УНП"', 'ROUTE_NODE', '9036'
    where not exists(select * from external_encoding_dictionaries where external_code = '129' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '105', 'ООО "ЛУКОЙЛ-Нижегороднефтеоргсинтез"', 'ROUTE_NODE', '9061'
    where not exists(select * from external_encoding_dictionaries where external_code = '105' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '103', 'АО "Газпромнефть-ОНПЗ"', 'ROUTE_NODE', '13372'
    where not exists(select * from external_encoding_dictionaries where external_code = '103' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '127', 'АО "Газпромнефть-МНПЗ"', 'ROUTE_NODE', '9315'
    where not exists(select * from external_encoding_dictionaries where external_code = '127' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '33890', 'Тихорецк (для налива, ООО «Славянск ЭКО»)', 'ROUTE_NODE', '8844'
    where not exists(select * from external_encoding_dictionaries where external_code = '33890' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '33252', 'Грушовая (для налива, ООО «Славянск ЭКО»)', 'ROUTE_NODE', '13367'
    where not exists(select * from external_encoding_dictionaries where external_code = '33252' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '131', 'АО "ТАИФ-НК"', 'ROUTE_NODE', '19278'
    where not exists(select * from external_encoding_dictionaries where external_code = '131' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65283', 'Порт "Приморск" далее РПК "Высоцк"', 'ROUTE_NODE', '18717'
    where not exists(select * from external_encoding_dictionaries where external_code = '65283' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '66206', 'НБ "Челябинск" (Нефтебаза Челябинск Челябинского Регионального управления ООО "ЛУКОЙЛ-Уралнефтепродукт")', 'ROUTE_NODE', '16565'
    where not exists(select * from external_encoding_dictionaries where external_code = '66206' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '68265', 'ЛПДС "Тихорецкая-1"', 'ROUTE_NODE', '19823'
    where not exists(select * from external_encoding_dictionaries where external_code = '68265' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '68464', 'ЛПДС "Тихорецкая-2"', 'ROUTE_NODE', '19836'
    where not exists(select * from external_encoding_dictionaries where external_code = '68464' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65284', 'ПСП "Новоселки"', 'ROUTE_NODE', '16211'
    where not exists(select * from external_encoding_dictionaries where external_code = '65284' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65269', 'НБ "Судогда" (ООО "ЛУКОЙЛ-Центрнефтепродукт")', 'ROUTE_NODE', '13055'
    where not exists(select * from external_encoding_dictionaries where external_code = '65269' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65278', 'НС "Солнечногорская"', 'ROUTE_NODE', '18921'
    where not exists(select * from external_encoding_dictionaries where external_code = '65278' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65253', 'ЛПДС "Воронеж"', 'ROUTE_NODE', '12830'
    where not exists(select * from external_encoding_dictionaries where external_code = '65253' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65255', 'ЛПДС "Никольское-1"', 'ROUTE_NODE', '19933'
    where not exists(select * from external_encoding_dictionaries where external_code = '65255' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65252', 'ЛПДС "Володарская"', 'ROUTE_NODE', '12829'
    where not exists(select * from external_encoding_dictionaries where external_code = '65252' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65275', 'НП "Брянск"', 'ROUTE_NODE', '9260'
    where not exists(select * from external_encoding_dictionaries where external_code = '65275' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65277', 'НС "Нагорная"', 'ROUTE_NODE', '19053'
    where not exists(select * from external_encoding_dictionaries where external_code = '65277' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65254', 'ЛПДС "Невская"', 'ROUTE_NODE', '18968'
    where not exists(select * from external_encoding_dictionaries where external_code = '65254' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '69262', 'ЛПДС "Воронеж-1"', 'ROUTE_NODE', '19892'
    where not exists(select * from external_encoding_dictionaries where external_code = '69262' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65267', 'НБ "Пром-Нефть-Сервис" (ООО "Пром-Нефть-Сервис")', 'ROUTE_NODE', '18836'
    where not exists(select * from external_encoding_dictionaries where external_code = '65267' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65240', 'а/п Домодедово (ООО "Домодедово Фьюэл Сервисиз")', 'ROUTE_NODE', '18929'
    where not exists(select * from external_encoding_dictionaries where external_code = '65240' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '65239', 'а/п Внуково (АО "ТЗС")', 'ROUTE_NODE', '18930'
    where not exists(select * from external_encoding_dictionaries where external_code = '65239' and belonging = 'TN' and document_type = 'ROUTE_NODE');

insert into external_encoding_dictionaries (id, belonging, external_code, description, document_type, dictionary_code)
select (md5(random()::text || clock_timestamp()::text)::uuid), 'TN', '66207', 'а/п Шереметьево (АО "АЭРО-Шереметьево")', 'ROUTE_NODE', '18931'
    where not exists(select * from external_encoding_dictionaries where external_code = '66207' and belonging = 'TN' and document_type = 'ROUTE_NODE');
