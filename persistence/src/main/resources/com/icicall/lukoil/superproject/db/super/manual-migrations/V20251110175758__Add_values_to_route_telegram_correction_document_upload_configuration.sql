with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group) as (
    values ('routeTelegramNumber', 'Номер МП', 'ROWS', 'REGEXP', true, '(\s+)МАРШРУТН(\S+)(\s+)ПОРУЧЕН(\S+)(\s+)№(\s*)(\S+)(\s+)ОТ', 7),
            ('routeTelegramDate', 'Дата МП', 'ROWS', 'REGEXP', true, '(\s+)МАРШРУТН(\S+)(\s+)ПОРУЧЕН(\S+)(\s+)№(.+)ОТ(\s+)(\d{2}\.\d{2}\.\d{4})(\s+)', 8))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, vals.regexp, vals.regexp_capturing_group, c.id
from vals, upload_configurations c
    where c.name = 'TN_ROUTE_TELEGRAM_CORRECTION_DOCUMENTS_CONFIG';
