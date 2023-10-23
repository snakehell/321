delete from transshipment_act_type_shipment_conditions;

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Железнодорожная накладная' and s.code = '1';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Коносамент' and s.code = '11';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Сторонний коносамент' and s.code = '11';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Автодорожная накладная' and s.code = '4';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Речная накладная' and s.code = '7';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Накладная по резервуару' and s.code = '5';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Акт приема-сдачи в трубу' and s.code = '6';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Прием на комиссию' and s.code = '1';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Прием на комиссию' and s.code = '4';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Прием на комиссию' and s.code = '5';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Прием на комиссию' and s.code = '6';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Прием на комиссию' and s.code = '7';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Прием на комиссию' and s.code = '11';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Акт приема' and s.code = '1';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Акт приема' and s.code = '4';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Акт приема' and s.code = '5';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Акт приема' and s.code = '6';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Акт приема' and s.code = '7';

insert into transshipment_act_type_shipment_conditions (transshipment_act_type_id, shipment_condition_id)
select t.id, s.id
from transshipment_act_types t, shipment_conditions s
where t.name = 'Акт приема' and s.code = '11';
