update plan_batches
set schedule_owner_id = counterparties.id
from counterparties
where plan_batches.schedule_owner_name is not null
  and plan_batches.schedule_owner_name = counterparties.name;

update transportation_orders
set schedule_owner_id = counterparties.id
from counterparties
where transportation_orders.schedule_owner_name is not null
  and transportation_orders.schedule_owner_name = counterparties.name;
