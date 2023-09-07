update transportation_orders t_order
set ccd = t_order.ccd_temporary;

update transportation_orders_aud t_order
set ccd = t_order.ccd_temporary;
