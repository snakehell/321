insert into upload_configurations(id, name, data_type, charset, sheet_index)
values (gen_random_uuid(), 'TN_OIL_ROUTE_TELEGRAM_RECONCILIATION_CONFIG', 'TN_ROUTE_TELEGRAM_RECONCILIATION', 'Cp866', null);

with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values ('reportDate', 'За дату', 'ROWS', 'REGEXP', true, 'Выполнение([\s|\w].+)за([\s|\w].+)года', 2, 'd MMMM yyyy'),
            ('routeTelegram', 'Номер_МП', 'COLUMNS', 'HEADER', true, null, null, null),
            ('routeTelegramStatus', 'Сост_МП/ЗП', 'COLUMNS', 'HEADER', true, null, null, null),
            ('routeTelegramDate', 'ДТ_Созд_МП', 'COLUMNS', 'HEADER', true, null, null, null),
            ('allocatedMass', 'С_Оф_МП', 'COLUMNS', 'HEADER', true, null, null, null),
            ('actualMass', 'С_Факт_МП', 'COLUMNS', 'HEADER', true, null, null, null),
            ('remain', 'С_Ост', 'COLUMNS', 'HEADER', true, null, null, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, vals.regexp, vals.regexp_capturing_group, vals.formats, c.id
from vals, upload_configurations c
    where c.name = 'TN_OIL_ROUTE_TELEGRAM_RECONCILIATION_CONFIG';
