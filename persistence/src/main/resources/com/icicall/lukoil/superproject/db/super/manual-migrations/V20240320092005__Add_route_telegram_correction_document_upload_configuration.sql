insert into upload_configurations(id, name, data_type, charset, sheet_index)
values (gen_random_uuid(), 'TN_ROUTE_TELEGRAM_CORRECTION_DOCUMENTS_CONFIG', 'TN_DOP_MP', 'windows-1251', null);

with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values ('number', 'Номер', 'ROWS', 'REGEXP', true, '(\s*)М А Р Ш Р У Т Н О Е(\s*)П О Р У Ч Е Н И Е(\s*)№(\s*)([\w|\W].+)(\s*)ОТ(\s*)(\w.+)', 5, null),
            ('createDate', 'Дата', 'ROWS', 'REGEXP', true, '(\s*)М А Р Ш Р У Т Н О Е(\s*)П О Р У Ч Е Н И Е(\s*)№(\s*)([\w|\W].+)(\s*)ОТ(\s*)(\w.+)', 8, 'd MMMM yyyy'),
            ('text', 'text', 'ROWS', 'HEADER', true, null, null, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, vals.regexp, vals.regexp_capturing_group, vals.formats, c.id
from vals, upload_configurations c
    where c.name = 'TN_ROUTE_TELEGRAM_CORRECTION_DOCUMENTS_CONFIG';
