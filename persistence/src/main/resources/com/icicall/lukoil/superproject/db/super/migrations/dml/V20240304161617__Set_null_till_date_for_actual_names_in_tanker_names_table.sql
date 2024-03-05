update tanker_names
set till_date = null
from (select tn_with_row_number.id
      from (select tn.id,
                   row_number() over (partition by tn.tanker_id order by since_date desc) as row_num
            from tanker_names tn) as tn_with_row_number
      where tn_with_row_number.row_num = 1) as res
where tanker_names.id = res.id;
