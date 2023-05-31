insert into upload_configurations(id, name, data_type)
values (md5(random()::text || clock_timestamp()::text)::uuid, 'TN_ROUTE_TELEGRAM_RECEIPTS_CONFIG', 'TN_ROUTE_TELEGRAM_RECEIPTS');

with vals (id, key, value) as (
    values (md5(random()::text || clock_timestamp()::text)::uuid, 'producer', 'НП_НПЗ'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'departurePoint', 'НП_П_Псп'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'destinationPoint', 'НП_С_ПСП'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'routeTelegram', 'НП_Номер_МП'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'receiptActNumber', 'НП_Номер_акта'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'receiptActDate', 'НП_Дата_акта'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'materialTechnicalResource', 'НП_Нефтепродукт'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'value', 'НП_Масса_Акт'),
            (md5(random()::text || clock_timestamp()::text)::uuid, 'consignor', 'НП_Гро'))
insert into upload_configuration_values(id, key, value, upload_configuration_id)
select vals.id, vals.key, vals.value, c.id from vals, upload_configurations c
where c.name = 'TN_ROUTE_TELEGRAM_RECEIPTS_CONFIG';
