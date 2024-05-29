create or replace view v_data_for_b2b_consolidated_report as
select positions.id                             as SH_ID,
       tankerloads.id                           as NOM_ID,
       route_nodes.code                         as PORT_CODE,
       pb.shipping_period                       as PERIOD,
       route_nodes.name                         as PORT_NAME,
       tanker_names.tanker_name_english         as VESSEL,
       acts.date                                as BLDATE,
       tankerloads.loading_order_position       as POSITION,
       unload_points.destinations::varchar      as UNLOAD_PORT,
       customers.name                           as BUYER_NAME,
       oil_types.name                           as OIL_TYPE_NAME,
       positions.value                          as QUANTITY_FACT_NET,
       position_amounts.value                   as QUANTITY_BBL
from transshipment_act_positions positions
           join transshipment_acts acts
                on positions.act_id = acts.id
           join transshipment_act_types act_types
                on acts.transshipment_act_type_id = act_types.id
           join plan_batches pb
                on positions.plan_batch_id = pb.id
           join route_nodes
                on acts.transshipment_point_id = route_nodes.id
           left join tankerload_positions tp
                on tp.id = positions.tankerload_position_id
           left join tankerloads
                on tankerloads.id = tp.tankerload_id
           left join counterparties customers
                on pb.customer_id = customers.id
           left join oil_types
                on oil_types.id = pb.oil_type_id
           left join transshipment_act_position_amounts position_amounts
                on position_amounts.position_id = positions.id and position_amounts.uom_id in (select id
                                                                                               from uoms u
                                                                                               where u.code = '267')
           left join lateral (
                    select string_agg(distinct unload_points.destination, ', ') as destinations
                    from loading_instruction_unload_points
                             join unload_points
                                 on loading_instruction_unload_points.unload_point_id = unload_points.id
                    where tp.loading_instruction_id = loading_instruction_unload_points.loading_instruction_id
                    ) unload_points on true
           left join lateral (
                    select tn.english_name as tanker_name_english
                    from tanker_names tn
                    where tn.tanker_id = acts.tanker_id
                    order by tn.since_date desc
                    limit 1
                    ) tanker_names on true
where acts.cargo_type = 'OIL'
and act_types.outside = false
and positions.deleted = false
and pb.deleted = false;

comment on view v_data_for_b2b_consolidated_report is 'Для получения детализированных данных по позициям первичных документов';
comment on column v_data_for_b2b_consolidated_report.SH_ID is 'ID позиции акта';
comment on column v_data_for_b2b_consolidated_report.NOM_ID is 'ID танкерной номинации';
comment on column v_data_for_b2b_consolidated_report.PORT_CODE is 'КССС код узла операции первичного документа';
comment on column v_data_for_b2b_consolidated_report.PERIOD is 'Месяц поставки плановой партии';
comment on column v_data_for_b2b_consolidated_report.PORT_NAME is 'Название узла операции первичного документа';
comment on column v_data_for_b2b_consolidated_report.VESSEL is 'Название транспортного средства';
comment on column v_data_for_b2b_consolidated_report.BLDATE is 'Дата первичного документа';
comment on column v_data_for_b2b_consolidated_report.POSITION is 'Позиция (очередность погрузки) танкерной номинации';
comment on column v_data_for_b2b_consolidated_report.UNLOAD_PORT is 'Пункт разгрузки';
comment on column v_data_for_b2b_consolidated_report.BUYER_NAME is 'Покупатель (название)';
comment on column v_data_for_b2b_consolidated_report.OIL_TYPE_NAME is 'Тип нефти';
comment on column v_data_for_b2b_consolidated_report.QUANTITY_FACT_NET is 'Масса нетто, т';
comment on column v_data_for_b2b_consolidated_report.QUANTITY_BBL is 'Объем, баррели';

grant select on v_data_for_b2b_consolidated_report to alpha;
