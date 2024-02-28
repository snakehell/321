with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values ('reportDate', 'За дату', 'ROWS', 'REGEXP', true, 'Справка по поставке([\\s|\\w].+)за([\\s|\\w].+)г.', 2, 'd MMMM yyyy'))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, vals.regexp, vals.regexp_capturing_group, vals.formats, c.id
from vals, upload_configurations c
    where c.name = 'TN_ROUTE_TELEGRAM_RECEIPTS_CONFIG';
