update tankerloads
set shipment_condition_id = sc.id
from shipment_conditions sc
where sc.code = '11';
