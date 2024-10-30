delete from upload_configuration_values where key = 'drainTillDate' and upload_configuration_id in (
    select c.id from upload_configurations c where c.name = 'BILL_OF_LADING_WITH_CONTAINERS_UPLOADS_CONFIG');

insert into upload_configuration_values(id, key, value, placement, search_binding, required,
                                        regexp, regexp_capturing_group, formats, upload_configuration_id)
select gen_random_uuid(), 'drainTillDate', 'Коносамент :', 'ROWS', 'REGEXP', true,
       'Коносамент :([\s|\w].+)от([\s|\w].+)', 2, null, c.id
from upload_configurations c
where c.name = 'BILL_OF_LADING_WITH_CONTAINERS_UPLOADS_CONFIG';
