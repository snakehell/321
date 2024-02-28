update tankerload_positions tp
    set tankerload_position_shipment_status = (select
                                                   case when exists(select *
                                                                    from transshipment_act_positions tap
                                                                    join transshipment_acts ta
                                                                        on ta.id = tap.act_id
                                                                    join transshipment_act_types tat
                                                                        on ta.transshipment_act_type_id = tat.id
                                                                    join shipment_conditions sc
                                                                        on ta.shipment_condition_id = sc.id
                                                                    where tat.action_type = 'DISPATCH'
                                                                        and tat.outside = false
                                                                        and sc.code = '11'
                                                                        and tap.tankerload_position_id = tp.id
                                                                        and tap.deleted = false)
                                                            then'LOADED'
                                                        when exists(select *
                                                                    from transshipment_act_positions tap
                                                                    join transshipment_acts ta
                                                                        on ta.id = tap.act_id
                                                                    join transshipment_act_types tat
                                                                        on ta.transshipment_act_type_id = tat.id
                                                                    join shipment_conditions sc
                                                                                  on ta.shipment_condition_id = sc.id
                                                                    where tat.action_type = 'DISPATCH'
                                                                        and tat.outside = true
                                                                        and sc.code = '11'
                                                                        and tap.tankerload_position_id = tp.id
                                                                        and tap.deleted = false)
                                                            then null
                                                            else 'UNSPECIFIED'
                                                        end)
from material_technical_resources mtr
where tp.material_id = mtr.id and mtr.code = '2054'
