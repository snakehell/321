with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values ('loadingInstruction', 'loadingInstruction', 'ROWS', 'REGEXP', true,
                'Реестр товаро-транспортных накладных к поручению №([\s|\w].+)от([\s|\w].+)', 1, null),
           ('loadingInstructionDate', 'loadingInstructionDate', 'ROWS', 'REGEXP', true,
                'Реестр товаро-транспортных накладных к поручению №([\s|\w].+)от([\s|\w].+)', 2, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, vals.regexp, vals.regexp_capturing_group, vals.formats, c.id
from vals, upload_configurations c
where c.name = 'BILL_OF_LADING_WITHOUT_CONTAINERS_UPLOADS_CONFIG';

with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats) as (
    values ('loadingInstruction', 'loadingInstruction', 'ROWS', 'REGEXP', true,
                'Поручения на отгрузку:([\s|\w].+)от([\s|\w].+)', 1, null),
           ('loadingInstructionDate', 'loadingInstructionDate', 'ROWS', 'REGEXP', true,
                'Поручения на отгрузку:([\s|\w].+)от([\s|\w].+)', 2, null))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, vals.regexp, vals.regexp_capturing_group, vals.formats, c.id
from vals, upload_configurations c
where c.name = 'BILL_OF_LADING_WITH_CONTAINERS_UPLOADS_CONFIG';
