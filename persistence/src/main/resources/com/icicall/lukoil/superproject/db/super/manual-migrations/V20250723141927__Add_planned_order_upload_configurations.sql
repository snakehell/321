insert into upload_configurations(id, name, display_name, data_type, charset, sheet_name)
values (gen_random_uuid(), 'QUARTER_PLANNED_ORDER_UPLOADS_CONFIG', 'Загрузка квартальной плановой заявки', 'QUARTER_PLANNED_ORDER_UPLOADS', 'Cp866', 'QForm');

with vals (key, value, placement, search_binding, required) as (
    values ('planningPeriodType', 'QUARTER', 'CONSTANT', 'HEADER', true),
           ('producerCode', 'counterparty', 'COLUMNS', 'HEADER', true),
           ('departurePointCode', 'route_node', 'COLUMNS', 'HEADER', true),
           ('salesPlaceCode', 'sales_place', 'COLUMNS', 'HEADER', true),
           ('group', 'group', 'COLUMNS', 'HEADER', true),
           ('name', 'name', 'COLUMNS', 'HEADER', true),
           ('amount1', 'm1', 'COLUMNS', 'HEADER', true),
           ('amount2', 'm2', 'COLUMNS', 'HEADER', true),
           ('amount3', 'm3', 'COLUMNS', 'HEADER', true))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
where c.name = 'QUARTER_PLANNED_ORDER_UPLOADS_CONFIG';


insert into upload_configurations(id, name, display_name, data_type, charset, sheet_name)
values (gen_random_uuid(), 'YEAR_PLANNED_ORDER_UPLOADS_CONFIG', 'Загрузка годовой плановой заявки', 'YEAR_PLANNED_ORDER_UPLOADS', 'Cp866', 'YForm');

with vals (key, value, placement, search_binding, required) as (
    values ('planningPeriodType', 'YEAR', 'CONSTANT', 'HEADER', true),
           ('productCode', 'material_technical_resources', 'COLUMNS', 'HEADER', true),
           ('producerCode', 'counterparty', 'COLUMNS', 'HEADER', true),
           ('departurePointCode', 'route_node', 'COLUMNS', 'HEADER', true),
           ('salesPlaceCode', 'sales_place', 'COLUMNS', 'HEADER', true),
           ('group', 'group', 'COLUMNS', 'HEADER', true),
           ('name', 'name', 'COLUMNS', 'HEADER', true),
           ('amount1', 'q1', 'COLUMNS', 'HEADER', true),
           ('amount2', 'q2', 'COLUMNS', 'HEADER', true),
           ('amount3', 'q3', 'COLUMNS', 'HEADER', true),
           ('amount4', 'q4', 'COLUMNS', 'HEADER', true))
insert into upload_configuration_values(id, key, value, placement, search_binding, required, upload_configuration_id)
select gen_random_uuid(), vals.key, vals.value, vals.placement, vals.search_binding, vals.required, c.id
from vals, upload_configurations c
where c.name = 'YEAR_PLANNED_ORDER_UPLOADS_CONFIG';
