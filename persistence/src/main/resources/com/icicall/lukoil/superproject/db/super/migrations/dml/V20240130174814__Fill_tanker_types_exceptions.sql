update tankers as t
set (tanker_type_id, tanker_sub_type_id, tanker_sub_sub_type_id) =
    ((select id from tanker_types where type_name = 'Tankers'),
     (select id from tanker_sub_types where sub_type_name = 'Oil Products Tanker'),
     (select id from tanker_sub_sub_types where sub_sub_type_name = 'Small'))
where t.id = '155726';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Несамоходная наливная баржа'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155710';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Несамоходная наливная баржа'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155711';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Несамоходная наливная баржа'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155713';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Несамоходная наливная баржа'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155714';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Несамоходная наливная баржа'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155715';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Несамоходная наливная баржа'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155716';

update tankers as t
set (tanker_type_id, tanker_sub_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Tankers'),
         (select id from tanker_sub_types where sub_type_name = 'Oil Products Tanker'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Small'))
where t.id = '155698';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Несамоходная наливная баржа'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155700';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'ББС'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155708';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'ББС'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155718';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'ББС'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155707';

update tankers as t
set (tanker_type_id, tanker_sub_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Tankers'),
         (select id from tanker_sub_types where sub_type_name = 'Oil Tankers'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Aframax / LRII'))
where t.id = '141504';

update tankers as t
set (tanker_type_id, tanker_sub_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Tankers'),
         (select id from tanker_sub_types where sub_type_name = 'Oil Products Tanker'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Small'))
where t.id = '155699';

update tankers as t
set (tanker_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'ББС'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'))
where t.id = '155725';

update tankers as t
set (tanker_type_id, tanker_sub_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Tankers'),
         (select id from tanker_sub_types where sub_type_name = 'Other Tankers'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Others'))
where t.id = '155694';

update tankers as t
set (tanker_type_id, tanker_sub_type_id, tanker_sub_sub_type_id) =
        ((select id from tanker_types where type_name = 'Tankers'),
         (select id from tanker_sub_types where sub_type_name = 'Oil Tankers'),
         (select id from tanker_sub_sub_types where sub_sub_type_name = 'Aframax / LRII'))
where t.id = '155695';
