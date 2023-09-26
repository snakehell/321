update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Коносамент')
    where shipment_condition_id = (select id from shipment_conditions where code = '9') and operation = 'DISPATCH';

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Акт приема-сдачи')
    where shipment_condition_id = (select id from shipment_conditions where code = '6') and operation = 'DISPATCH';

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Накладная')
    where shipment_condition_id in (select id from shipment_conditions where code not in ('6', '9')) and operation = 'DISPATCH';

update transshipment_acts
set transshipment_act_type_id = (select id from transshipment_act_types where name = 'Акт приема-передачи')
    where operation = 'RECEIPT';
