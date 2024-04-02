insert into loading_instruction_unload_points (id, loading_instruction_id, unload_point_id)
select md5(random()::text || clock_timestamp()::text)::uuid, li.id, li.unload_point_id
from loading_instructions li
where li.unload_point_id is not null;
