insert into upload_configurations(id, name, data_type, charset, sheet_index)
values (gen_random_uuid(), 'TN_PAYMENT_ASSIGNMENT_REMOVAL_DOCUMENTS_CONFIG', 'TN_REMOV_ZP', 'windows-1251', null);

with vals (key, value, placement, search_binding, required, regexp, regexp_capturing_group, formats)
         as (values ('number', 'Номер', 'ROWS', 'REGEXP', true,
                     'Номер(\s*)заказа(\s*):(\s*)([\w|\W].+)(\s*)от(\s*)(\w.+)', 4, null),
                    ('text', 'text', 'ROWS', 'HEADER', true, null, null, null))
insert
into upload_configuration_values(id, key, value, placement, search_binding, required, regexp, regexp_capturing_group,
                                 formats, upload_configuration_id)
select gen_random_uuid(),
       vals.key,
       vals.value,
       vals.placement,
       vals.search_binding,
       vals.required,
       vals.regexp,
       vals.regexp_capturing_group,
       vals.formats,
       c.id
from vals,
     upload_configurations c
where c.name = 'TN_PAYMENT_ASSIGNMENT_REMOVAL_DOCUMENTS_CONFIG';
