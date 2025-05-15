insert into counterparties(id, code, name, short_name, full_name, english_name,address, post_address, phone, okpo, inn, railway_code, active, country_id)
select
    gen_random_uuid(),
    '1071',
    'ПАО "ЛУКОЙЛ"',
    null,
    'Публичное акционерное общество "Нефтяная компания "ЛУКОЙЛ"',
    'PJSC "LUKOIL"',
    '101000, Г.МОСКВА, Б-Р СРЕТЕНСКИЙ, Д.11',
    'РОССИЯ, 101000, ГОРОД МОСКВА, Б-Р СРЕТЕНСКИЙ, Д.11',
    '(495) 627-44-44; +78934784829',
    '00044434',
    '7708004767',
    '5667444',
    true,
    (select id from countries where code = '179')
where not exists (select 1 from counterparties where code = '1071');
