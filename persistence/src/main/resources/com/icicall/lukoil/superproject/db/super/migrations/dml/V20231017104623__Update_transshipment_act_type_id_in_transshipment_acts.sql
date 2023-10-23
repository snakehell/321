update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Железнодорожная накладная')
where transshipment_act_type_id = (select id from transshipment_act_types where name = 'Накладная')
 and shipment_condition_id = (select id from shipment_conditions where code = '1');

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Автодорожная накладная')
where transshipment_act_type_id = (select id from transshipment_act_types where name = 'Накладная')
  and shipment_condition_id = (select id from shipment_conditions where code = '4');

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Речная накладная')
where transshipment_act_type_id = (select id from transshipment_act_types where name = 'Накладная')
  and shipment_condition_id = (select id from shipment_conditions where code = '7');

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Накладная по резервуару')
where transshipment_act_type_id = (select id from transshipment_act_types where name = 'Накладная')
  and shipment_condition_id = (select id from shipment_conditions where code = '5');

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Коносамент')
where transshipment_act_type_id = (select id from transshipment_act_types where name = 'Накладная')
  and shipment_condition_id = (select id from shipment_conditions where code = '11');

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Акт приема-сдачи в трубу')
where transshipment_act_type_id = (select id from transshipment_act_types where name = 'Накладная')
  and shipment_condition_id = (select id from shipment_conditions where code = '6');

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Акт приема')
where transshipment_act_type_id in (select id from transshipment_act_types where name in ('Акт общей формы', 'Акт слива', 'УПД', 'Акт общей формы'));
