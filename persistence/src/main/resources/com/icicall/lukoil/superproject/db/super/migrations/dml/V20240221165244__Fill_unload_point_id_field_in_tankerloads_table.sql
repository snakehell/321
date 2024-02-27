update tankerloads as t
set unload_point_id = source.unload_points[1]
from (select li.tankerload_id, array_agg(distinct li.unload_point_id) as unload_points
      from loading_instructions li
      group by li.tankerload_id
      having count(distinct coalesce(li.unload_point_id::varchar, '')) = 1) source
where source.tankerload_id = t.id;
