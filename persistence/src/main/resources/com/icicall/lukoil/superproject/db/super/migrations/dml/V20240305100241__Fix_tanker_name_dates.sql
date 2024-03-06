update tanker_names tn
set since_date = tanker_names_to_update.since_date - INTERVAL '1 day'
from (select tanker_names_to_update.id,
             tanker_names_to_update.since_date
      from (select tn.id,
                   tn.since_date,
                   lead(till_date) over (partition by tanker_id order by since_date desc) as next_till_date
            from tanker_names tn) as tanker_names_to_update
      where (since_date - next_till_date) > 1) as tanker_names_to_update
where tn.id = tanker_names_to_update.id;
