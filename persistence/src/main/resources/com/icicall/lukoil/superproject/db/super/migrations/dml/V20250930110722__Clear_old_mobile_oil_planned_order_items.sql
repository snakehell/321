update planned_order_items
set amount = null
where id in (select distinct planned_order_items.id
             from planned_order_items
                      join planned_orders
                           on planned_order_items.planned_order_id = planned_orders.id
                      join planned_order_settings
                           on planned_orders.id = planned_order_settings.planned_order_id
                      join producers_route_nodes
                           on planned_order_settings.id = producers_route_nodes.setting_id
             where planned_orders.cargo_type = 'OIL'
               and planned_order_items.type = 'MOBILE_OIL'
               and producers_route_nodes.remains_equal_zero = true
               and producers_route_nodes.departure_point_id = planned_order_items.departure_point_id
               and producers_route_nodes.producer_id = planned_order_items.producer_id);
