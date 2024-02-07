update tankers as t set tanker_sub_sub_type_id = sst.id
    from tanker_sub_sub_types sst
where sst.sub_sub_type_name = t.sub_sub_type;

update tankers as t
set tanker_sub_sub_type_id = (select id
                              from tanker_sub_sub_types
                              where sub_sub_type_name = 'Coastal')
where t.tanker_type_id in (select id
                          from tanker_types
                          where type_name in ('Несамоходная наливная баржа', 'ББС'));
