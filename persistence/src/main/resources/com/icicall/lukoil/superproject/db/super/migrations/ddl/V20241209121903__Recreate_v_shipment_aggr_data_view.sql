drop view if exists v_shipment_aggr_data;

--В связи с добавлением признака удаления для позиций танкерной номинации из выборки были исключены удаленные позиции.
create or replace view v_shipment_aggr_data as
select acts.date                                                        as BL_DATE,
       plan_batches_info.direction_codes::varchar                       as DIRECTION_CODE,
       plan_batches_info.directions::varchar                            as DIRECTION,
       plan_batches_info.external_codes::varchar                        as GR_DISTR_ID,
       t.id                                                             as OILVEHICLES_ID,
       tanker_names.tanker_name_english                                 as VESSEL_NAME,
       t.imo                                                            as VESSEL_IMO,
       case when u.code = '122' then acts.value else net.value end      as NET,
       gross.value                                                      as GROSS,
       case when u.code = '2553' then acts.value else astm.value end    as ASTM,
       bbl.value                                                        as BBL,
       density_20.value                                                 as DENSITY_COEFF,
       conversion_table_positions.kbbl                                  as MTB_RATIO,
       unique_unload_points.id::varchar                                 as DISTRICT_ID,
       unique_unload_points.names::varchar                              as UNLOAD_PORT,
       plan_batches_info.buyer_names::varchar                           as BUYER_NAME,
       plan_batches_info.codes::varchar                                 as ROUTE_CODE,
       plan_batches_info.producer_names::varchar                        as PRODUCER_NAME,
       bo.is_agent                                                      as IS_AGENT,
       plan_batches_info.owner_names::varchar                           as OWNER_NAME
from transshipment_acts acts
         join uoms u
              on acts.uom_id = u.id
         join transshipment_act_types types
              on acts.transshipment_act_type_id = types.id
         left join tankers t
                   on acts.tanker_id = t.id
         left join transshipment_act_volume_weight_recalc_params table_number
                   on acts.id = table_number.act_id
                       and table_number.code = 'CONVERSION_TABLE_NUMBER'
         left join transshipment_act_volume_weight_recalc_params density_20
                   on acts.id = density_20.act_id
                       and density_20.code = 'DENSITY_20'
         left join oil_density_mass_conversion_tables conversion_tables
                   on conversion_tables.code = table_number.string_value
         left join oil_density_mass_conversion_table_positions conversion_table_positions
                   on conversion_table_positions.oil_density_mass_conversion_table_id = conversion_tables.id
                       and conversion_table_positions.density_20 = density_20.value
         left join transshipment_act_amounts gross
                   on acts.id = gross.transshipment_act_id
                       and gross.uom_id in (select id from uoms where code = '388')
         left join transshipment_act_amounts net
                   on acts.id = net.transshipment_act_id
                       and net.uom_id in (select id from uoms where code = '122')
         left join transshipment_act_amounts bbl
                   on acts.id = bbl.transshipment_act_id
                       and bbl.uom_id in (select id from uoms where code = '267')
         left join transshipment_act_amounts astm
                   on acts.id = astm.transshipment_act_id
                       and astm.uom_id in (select id from uoms where code = '2553')
         left join lateral (select tanker_names.english_name as tanker_name_english
                            from tanker_names
                            where tanker_names.tanker_id = acts.tanker_id
                            order by tanker_names.till_date desc
                            limit 1
    ) tanker_names on true
         left join lateral (select string_agg(distinct text(r.code), ', ') as codes,
                                   string_agg(distinct text(sp.code),', ')  as direction_codes,
                                   string_agg(distinct text(sp.name),', ')  as directions,
                                   string_agg(distinct text(ed.external_code),', ')  as external_codes,
                                   string_agg(distinct text(buyer.name),', ') as buyer_names,
                                   string_agg(distinct text(owner.name),', ') as owner_names,
                                   string_agg(distinct text(producer.name),', ') as producer_names
                            from transshipment_act_positions tap
                                     join plan_batches pb
                                          on tap.plan_batch_id = pb.id
                                     left join shipping_documents sd
                                               on pb.id = sd.plan_batch_id
                                     left join routes r
                                               on sd.route_id = r.id
                                     left join sales_places sp
                                               on pb.sales_place_id = sp.id
                                     left join enlarged_directions ed
                                               on sp.enlarged_direction_id = ed.id
                                     left join counterparties buyer
                                               on pb.customer_id = buyer.id
                                     left join counterparties producer
                                               on pb.producer_id = producer.id
                                     left join contracts c
                                               on pb.purchase_contract_id = c.id
                                     left join counterparties owner
                                               on c.customer_id = owner.id
                            where acts.id = tap.act_id
                              and not tap.deleted
                              and not pb.deleted
    ) plan_batches_info on true
         left join lateral (select case when exists(select 1
                                                    from business_operations bo
                                                             join plan_batches pb
                                                                  on bo.id = pb.business_operation_id
                                                             join transshipment_act_positions tap
                                                                  on pb.id = tap.plan_batch_id
                                                    where bo.plan_batch_type = 'AGENT_OIL'
                                                      and acts.id = tap.act_id
                                                      and not tap.deleted
                                                      and not pb.deleted) then 1 else 0 end as is_agent
    ) bo on true
         left join lateral (select string_agg(distinct text(up.id), ', ') as id,
                                   string_agg(distinct text(up.destination), ', ') as names
                            from unload_points up
                                     join loading_instruction_unload_points liup
                                          on up.id = liup.unload_point_id
                                     join tankerload_positions tlp
                                          on liup.loading_instruction_id = tlp.loading_instruction_id
                                     join transshipment_act_positions tap
                                          on tlp.id = tap.tankerload_position_id
                            where acts.id = tap.act_id
                              and not tap.deleted
                              and not tlp.deleted
    ) unique_unload_points on true
where acts.cargo_type = 'OIL'
  and not types.outside
  and exists(select 1
             from transshipment_act_positions
             where transshipment_act_positions.act_id = acts.id
               and not transshipment_act_positions.deleted);

comment on view v_shipment_aggr_data is 'Для получения агрегированных данных по отгрузкам';
comment on column v_shipment_aggr_data.BL_DATE is 'Дата документа';
comment on column v_shipment_aggr_data.DIRECTION_CODE is 'Район сбыта (КССС-код)';
comment on column v_shipment_aggr_data.DIRECTION is 'Направление поставки (название)';
comment on column v_shipment_aggr_data.GR_DISTR_ID is 'ID укрупненного направления';
comment on column v_shipment_aggr_data.OILVEHICLES_ID is 'ID танкера';
comment on column v_shipment_aggr_data.VESSEL_NAME is 'Актуальное название танкера';
comment on column v_shipment_aggr_data.VESSEL_IMO is 'IMO танкера';
comment on column v_shipment_aggr_data.NET is 'Масса, т';
comment on column v_shipment_aggr_data.GROSS is 'Масса, брутто';
comment on column v_shipment_aggr_data.ASTM is 'Масса, ASTM';
comment on column v_shipment_aggr_data.BBL is 'Объем, баррель';
comment on column v_shipment_aggr_data.DENSITY_COEFF is 'Плотность нефти при 20 °C';
comment on column v_shipment_aggr_data.MTB_RATIO is 'Коэффициент пересчета тонн в баррели';
comment on column v_shipment_aggr_data.DISTRICT_ID is 'ID пунктов разгрузки';
comment on column v_shipment_aggr_data.UNLOAD_PORT is 'Названия пунктов разгрузки';
comment on column v_shipment_aggr_data.BUYER_NAME is 'Покупатель (название)';
comment on column v_shipment_aggr_data.ROUTE_CODE is 'Маршрут (код ТН)';
comment on column v_shipment_aggr_data.PRODUCER_NAME is 'Производитель (название)';
comment on column v_shipment_aggr_data.IS_AGENT is 'Признак агентской партии';
comment on column v_shipment_aggr_data.OWNER_NAME is 'Наименование контрагента из договора комиссии/закупки';

grant select on v_shipment_aggr_data to alpha;
