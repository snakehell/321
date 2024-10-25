-- UPDATE OUTGOING_NUMBER FOR ORDERS IN 2024 [OIL]
update transportation_orders t_order
set outgoing_number = t_order.serial_number
from (select t_order.id,
             serial_number
      from transportation_orders t_order
               join plan_batches pb on pb.id = t_order.plan_batch_id
      where pb.cargo_type = 'OIL'
        and t_order.number like 'Н24050%'
        and (t_order.outgoing_number_date >= '2024-01-01' and t_order.outgoing_number_date <= '2024-12-31')
        and (t_order.shipping_period >= '2024-01-01' and t_order.shipping_period <= '2024-12-31')
      order by serial_number, change_number) updatable_order
where updatable_order.id = t_order.id;

-- UPDATE OUTGOING_NUMBER FOR ORDERS IN 2024 [OIL_PRODUCT]
update transportation_orders t_order
set outgoing_number = t_order.serial_number
from (select t_order.id,
             serial_number
      from transportation_orders t_order
               join plan_batches pb on pb.id = t_order.plan_batch_id
      where pb.cargo_type = 'OIL_PRODUCT'
        and t_order.number like 'НП24050%'
        and (t_order.outgoing_number_date >= '2024-01-01' and t_order.outgoing_number_date <= '2024-12-31')
        and (t_order.shipping_period >= '2024-01-01' and t_order.shipping_period <= '2024-12-31')
      order by serial_number, change_number) updatable_order
where updatable_order.id = t_order.id;
