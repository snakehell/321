insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Кременчугский НПЗ'
where not exists (select * from enlarged_directions where name = 'Кременчугский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Хабаровский НПЗ'
where not exists (select * from enlarged_directions where name = 'Хабаровский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Мажейкский НПЗ'
where not exists (select * from enlarged_directions where name = 'Мажейкский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Высоцк'
where not exists (select * from enlarged_directions where name = 'Высоцк');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'КТК'
where not exists (select * from enlarged_directions where name = 'КТК');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Московский НПЗ'
where not exists (select * from enlarged_directions where name = 'Московский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Пермский НПЗ'
where not exists (select * from enlarged_directions where name = 'Пермский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Уфимский НПЗ'
where not exists (select * from enlarged_directions where name = 'Уфимский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'НАФТАН'
where not exists (select * from enlarged_directions where name = 'НАФТАН');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Мууга'
where not exists (select * from enlarged_directions where name = 'Мууга');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Новороссийск'
where not exists (select * from enlarged_directions where name = 'Новороссийск');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Салаватнефтеоргсинтез'
where not exists (select * from enlarged_directions where name = 'Салаватнефтеоргсинтез');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Словакия'
where not exists (select * from enlarged_directions where name = 'Словакия');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Одесса'
where not exists (select * from enlarged_directions where name = 'Одесса');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Одесский НПЗ'
where not exists (select * from enlarged_directions where name = 'Одесский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Туапсинский НПЗ'
where not exists (select * from enlarged_directions where name = 'Туапсинский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Марийский НПЗ'
where not exists (select * from enlarged_directions where name = 'Марийский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Туапсе'
where not exists (select * from enlarged_directions where name = 'Туапсе');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Ухтинский НПЗ'
where not exists (select * from enlarged_directions where name = 'Ухтинский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ОАО "Уфанефтехим"'
where not exists (select * from enlarged_directions where name = 'ОАО "Уфанефтехим"');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Таллин'
where not exists (select * from enlarged_directions where name = 'Таллин');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'НПЗ РИКО'
where not exists (select * from enlarged_directions where name = 'НПЗ РИКО');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Ангарский УНН'
where not exists (select * from enlarged_directions where name = 'Ангарский УНН');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ст. Броды'
where not exists (select * from enlarged_directions where name = 'ст. Броды');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Надворнянский НПЗ'
where not exists (select * from enlarged_directions where name = 'Надворнянский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Астрахань'
where not exists (select * from enlarged_directions where name = 'Астрахань');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Волгоградский НПЗ'
where not exists (select * from enlarged_directions where name = 'Волгоградский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Комсомольский НПЗ'
where not exists (select * from enlarged_directions where name = 'Комсомольский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Краснодарский НПЗ'
where not exists (select * from enlarged_directions where name = 'Краснодарский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Башнефтехимзаводы'
where not exists (select * from enlarged_directions where name = 'Башнефтехимзаводы');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Украина'
where not exists (select * from enlarged_directions where name = 'Украина');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'порт Керчь'
where not exists (select * from enlarged_directions where name = 'порт Керчь');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Мурманск'
where not exists (select * from enlarged_directions where name = 'Мурманск');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Южный'
where not exists (select * from enlarged_directions where name = 'Южный');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ст. Ветлосян'
where not exists (select * from enlarged_directions where name = 'ст. Ветлосян');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Павлодарский НХЗ'
where not exists (select * from enlarged_directions where name = 'Павлодарский НХЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Клявлинский НПЗ'
where not exists (select * from enlarged_directions where name = 'Клявлинский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Сибнефтепровод'
where not exists (select * from enlarged_directions where name = 'Сибнефтепровод');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Орскнефтеоргсинтез'
where not exists (select * from enlarged_directions where name = 'Орскнефтеоргсинтез');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Грушевая'
where not exists (select * from enlarged_directions where name = 'Грушевая');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Омский НПЗ'
where not exists (select * from enlarged_directions where name = 'Омский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Литва'
where not exists (select * from enlarged_directions where name = 'Литва');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Лисичанский НПЗ'
where not exists (select * from enlarged_directions where name = 'Лисичанский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Варандей'
where not exists (select * from enlarged_directions where name = 'Варандей');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Афипский НПЗ'
where not exists (select * from enlarged_directions where name = 'Афипский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'НОРСИ'
where not exists (select * from enlarged_directions where name = 'НОРСИ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Лиепая'
where not exists (select * from enlarged_directions where name = 'Лиепая');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Германия'
where not exists (select * from enlarged_directions where name = 'Германия');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Польша'
where not exists (select * from enlarged_directions where name = 'Польша');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Гданьск'
where not exists (select * from enlarged_directions where name = 'Гданьск');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Архангельск'
where not exists (select * from enlarged_directions where name = 'Архангельск');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Николаевск'
where not exists (select * from enlarged_directions where name = 'Николаевск');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ст. Трусово'
where not exists (select * from enlarged_directions where name = 'ст. Трусово');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ст. Зелецино'
where not exists (select * from enlarged_directions where name = 'ст. Зелецино');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Новоуфимский НПЗ'
where not exists (select * from enlarged_directions where name = 'Новоуфимский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Венгрия'
where not exists (select * from enlarged_directions where name = 'Венгрия');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Чимкентский НПЗ'
where not exists (select * from enlarged_directions where name = 'Чимкентский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Антипинский НПЗ'
where not exists (select * from enlarged_directions where name = 'Антипинский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Херсонский НПЗ'
where not exists (select * from enlarged_directions where name = 'Херсонский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Приморск'
where not exists (select * from enlarged_directions where name = 'Приморск');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Татьянка'
where not exists (select * from enlarged_directions where name = 'Татьянка');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Мозырский НПЗ'
where not exists (select * from enlarged_directions where name = 'Мозырский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Рига'
where not exists (select * from enlarged_directions where name = 'Рига');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Китай'
where not exists (select * from enlarged_directions where name = 'Китай');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Румыния'
where not exists (select * from enlarged_directions where name = 'Румыния');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Новокуйбышевский НПЗ'
where not exists (select * from enlarged_directions where name = 'Новокуйбышевский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Чехия'
where not exists (select * from enlarged_directions where name = 'Чехия');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Рязанский НПЗ'
where not exists (select * from enlarged_directions where name = 'Рязанский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ст. Татьянка'
where not exists (select * from enlarged_directions where name = 'ст. Татьянка');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Николаевская н/б'
where not exists (select * from enlarged_directions where name = 'Николаевская н/б');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Вентспилс'
where not exists (select * from enlarged_directions where name = 'Вентспилс');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Ярославский НПЗ'
where not exists (select * from enlarged_directions where name = 'Ярославский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Ильский НПЗ'
where not exists (select * from enlarged_directions where name = 'Ильский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Новошахтинский НПЗ'
where not exists (select * from enlarged_directions where name = 'Новошахтинский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Усинский НПЗ'
where not exists (select * from enlarged_directions where name = 'Усинский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Крутогорский НПЗ'
where not exists (select * from enlarged_directions where name = 'Крутогорский НПЗ');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Усть-Луга'
where not exists (select * from enlarged_directions where name = 'Усть-Луга');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Калининград'
where not exists (select * from enlarged_directions where name = 'Калининград');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Козьмино'
where not exists (select * from enlarged_directions where name = 'Козьмино');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Каспий'
where not exists (select * from enlarged_directions where name = 'Каспий');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'НПС Комсомольская'
where not exists (select * from enlarged_directions where name = 'НПС Комсомольская');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ЛЗС'
where not exists (select * from enlarged_directions where name = 'ЛЗС');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Коми'
where not exists (select * from enlarged_directions where name = 'Коми');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Пермь'
where not exists (select * from enlarged_directions where name = 'Пермь');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'Кедровое'
where not exists (select * from enlarged_directions where name = 'Кедровое');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'АО "ГАЗПРОМНЕФТЬ-ОНПЗ"'
where not exists (select * from enlarged_directions where name = 'АО "ГАЗПРОМНЕФТЬ-ОНПЗ"');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ООО "Славянск ЭКО"'
where not exists (select * from enlarged_directions where name = 'ООО "Славянск ЭКО"');

insert into enlarged_directions(id, name)
select md5(random()::text || clock_timestamp()::text)::uuid, 'ОАО Газпромнефть-МНПЗ'
where not exists (select * from enlarged_directions where name = 'ОАО Газпромнефть-МНПЗ');
