update tankers as t set tanker_type_id = types.id
from tanker_types types
where types.type_name = t.type and t.type in ('Bulkers', 'Container / Roro', 'Miscellaneous', 'Tankers', 'ББС');

update tankers as t
set tanker_type_id = (select id
                      from tanker_types
                      where type_name = 'Chemical/Oil Products Tanker')
where t.type in ('Chemical/Oil Products Tanke');

update tankers as t
set tanker_type_id = (select id
                      from tanker_types
                      where type_name = 'Несамоходная наливная баржа')
where t.type in ('Несамоходная наливная баржа', 'Несамоходная нефтеналивная баржа', 'Нефтеналивная баржа');
