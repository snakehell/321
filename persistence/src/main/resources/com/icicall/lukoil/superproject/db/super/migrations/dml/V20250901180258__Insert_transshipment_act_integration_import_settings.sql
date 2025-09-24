with settings_data (action_type, cargo_movement_type_keys_filter, subdivision_codes_filter,
                    exporter_codes_filter, transport_type_code_filter, shipment_condition_code, transshipment_point_code) as (
    values ('DISPATCH', '{"main":{"code":"SHIPMENT_FROM_STORAGE","acceptanceTransportNumberRequired":false},"previousStage":[{"code":"LOADING_ON_STORAGE","acceptanceTransportNumberRequired":true}]}',
                '2165466', '1071', '1', '11', null))
insert into transshipment_act_integration_import_settings(action_type, cargo_movement_type_keys_filter, subdivision_codes_filter, exporter_codes_filter,
                                                          transport_type_code_filter, shipment_condition_id, transport_hub_id, transshipment_point_id)
select m.action_type, m.cargo_movement_type_keys_filter, m.subdivision_codes_filter, m.exporter_codes_filter,
       m.transport_type_code_filter, sc.id, th.id, tp.id
from settings_data m
    join shipment_conditions sc on sc.code = m.shipment_condition_code
    join transport_hubs th on th.own_terminal and th.name ilike '%высоцк%'
    left join route_nodes tp on tp.code = m.transshipment_point_code
where not exists(select * from transshipment_act_integration_import_settings f
                          where f.action_type = m.action_type
                            and f.cargo_movement_type_keys_filter = m.cargo_movement_type_keys_filter
                            and f.subdivision_codes_filter = m.subdivision_codes_filter
                            and f.exporter_codes_filter = m.exporter_codes_filter
                            and f.transport_type_code_filter is not distinct from m.transport_type_code_filter);
