insert into upload_configurations(id, name, data_type, charset, sheet_index)
values (gen_random_uuid(), 'TN_PAYMENT_CORRECTION_DOCUMENTS_CONFIG', 'TN_DP_PAY', 'Cp866', null);

insert into upload_configuration_values(id, key, value, placement, search_binding, required, regexp,
                                        regexp_capturing_group, formats, upload_configuration_id)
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
from upload_configuration_values vals
    join upload_configurations s on s.id = vals.upload_configuration_id
    join upload_configurations c on c.name = 'TN_PAYMENT_CORRECTION_DOCUMENTS_CONFIG'
where s.name = 'TN_PAYMENT_DOCUMENTS_CONFIG';
