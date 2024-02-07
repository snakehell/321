insert into tanker_types_tanker_sub_sub_types(type_id, sub_sub_type_id)
values ((select id from tanker_types where type_name = 'Tankers'),
        (select id from tanker_sub_sub_types where sub_sub_type_name = 'Small'));

insert into tanker_types_tanker_sub_sub_types(type_id, sub_sub_type_id)
values ((select id from tanker_types where type_name = 'ББС'),
        (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'));

insert into tanker_types_tanker_sub_sub_types(type_id, sub_sub_type_id)
values ((select id from tanker_types where type_name = 'Несамоходная наливная баржа'),
        (select id from tanker_sub_sub_types where sub_sub_type_name = 'Coastal'));
