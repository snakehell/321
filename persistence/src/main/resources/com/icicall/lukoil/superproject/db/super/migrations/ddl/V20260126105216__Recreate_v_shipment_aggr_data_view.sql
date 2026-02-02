-- Скорректировано отображение поля NET2:
-- раньше выводилась Масса нетто ASTM из дополнительных ЕИ позиции первичного документа, т, теперь Масса нетто ГОСТ из дополнительных ЕИ позиции первичного документа, т
create or replace view v_shipment_aggr_data as
with detail_info as
         (select acts.date                                                                    as BL_DATE,
                 sp.code                                                                      as DIRECTION_CODE,
                 sp.name                                                                      as DIRECTION,
                 ed.external_code                                                             as GR_DISTR_ID,
                 t.id                                                                         as OILVEHICLES_ID,
                 tanker_names.tanker_name_russian                                             as VESSEL_NAME,
                 t.imo                                                                        as VESSEL_IMO,
                 tap.value                                                                    as NET,
                 gross.value                                                                  as GROSS,
                 net_2.value                                                                  as NET2,
                 bbl.value                                                                    as BBL,
                 density_20.value                                                             as DENSITY_COEFF,
                 conversion_table_positions.kbbl                                              as MTB_RATIO,
                 up.id                                                                        as DISTRICT_ID,
                 up.destination                                                               as UNLOAD_PORT,
                 buyer.name                                                                   as BUYER_NAME,
                 r.code                                                                       as ROUTE_CODE,
                 producer.name                                                                as PRODUCER_NAME,
                 case when bo.plan_batch_type = 'AGENT_OIL' then 1 else 0 end                 as IS_AGENT,
                 owner.name                                                                   as OWNER_NAME,
                 tankerloads.loading_order_position                                           as NOM_POS,
                 ot.code                                                                      as OIL_TYPE,
                 case when (count(up.id) over (partition by tlp.id)) = 0 then 1
                      else count(up.id) over (partition by tlp.id) end                        as DENOMINATOR
          from plan_batches pb
                   join business_operations bo
                        on pb.business_operation_id = bo.id
                   left join sales_places sp
                             on pb.sales_place_id = sp.id
                   left join enlarged_directions ed
                             on sp.enlarged_direction_id = ed.id
                   left join transshipment_act_positions tap
                             on tap.plan_batch_id = pb.id
                                 and not tap.deleted
                   left join transshipment_acts acts
                             on acts.id = tap.act_id
                   left join tankers t
                             on acts.tanker_id = t.id
                   left join transshipment_act_types types
                             on acts.transshipment_act_type_id = types.id
                   left join transshipment_act_position_amounts gross
                             on tap.id = gross.position_id
                                 and gross.uom_id in (select id from uoms where code = '388')
                   left join transshipment_act_position_amounts net_2
                             on tap.id = net_2.position_id
                                 and net_2.uom_id in (select id from uoms where code = '122')
                   left join transshipment_act_position_amounts bbl
                             on tap.id = bbl.position_id
                                 and bbl.uom_id in (select id from uoms where code = '267')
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
                   left join tankerload_positions tlp
                             on tap.tankerload_position_id = tlp.id
                                 and not tlp.deleted
                   left join loading_instruction_unload_points liup
                             on liup.loading_instruction_id = tlp.loading_instruction_id
                   left join unload_points up
                             on liup.unload_point_id = up.id
                   left join contracts sc
                             on pb.sales_contract_id = sc.id
                   left join lateral get_counterparty_data(sc.customer_id, acts.date) buyer on true
                   left join shipping_documents sd
                             on pb.id = sd.plan_batch_id
                   left join routes r
                             on sd.route_id = r.id
                   left join lateral get_counterparty_data(pb.producer_id, acts.date) producer on true
                   left join contracts c
                             on pb.purchase_contract_id = c.id
                   left join lateral get_counterparty_data(c.customer_id, acts.date) owner on true
                   left join oil_types ot
                             on pb.oil_type_id = ot.id
                   left join tankerloads
                             on tlp.tankerload_id = tankerloads.id
                   left join lateral (select tanker_names.name as tanker_name_russian
                                      from tanker_names
                                      where tanker_names.tanker_id = acts.tanker_id
                                        and acts.date >= tanker_names.since_date
                                        and (acts.date <= tanker_names.till_date
                                          or tanker_names.till_date is null)
              ) tanker_names on true
          where pb.cargo_type = 'OIL'
            and not pb.deleted
            and types.outside is distinct from true
            and types.action_type is distinct from 'COMMISSION_ACCEPTANCE'
            and not exists(select 1
                           from transshipment_act_positions next_positions
                                    join transshipment_acts next_acts
                                         on next_positions.act_id = next_acts.id
                                    join transshipment_act_types next_act_type
                                         on next_act_type.id = next_acts.transshipment_act_type_id
                           where not next_positions.deleted
                             and not next_act_type.outside
                             and next_positions.previous_act_id = acts.id))
select di.BL_DATE,
       di.DIRECTION_CODE,
       di.DIRECTION,
       di.GR_DISTR_ID,
       di.OILVEHICLES_ID,
       di.VESSEL_NAME,
       di.VESSEL_IMO,
       sum(di.NET / di.DENOMINATOR)::numeric(16, 3) as NET,
       sum(di.GROSS / di.DENOMINATOR)::numeric(16, 3) as GROSS,
       sum(di.NET2 / di.DENOMINATOR)::numeric(16, 3) as NET2,
       sum(di.BBL / di.DENOMINATOR)::numeric(16, 3) as BBL,
       di.DENSITY_COEFF,
       di.MTB_RATIO,
       string_agg(distinct text(di.DISTRICT_ID), ', ')::varchar as DISTRICT_ID,
       string_agg(distinct text(di.UNLOAD_PORT), ', ')::varchar as UNLOAD_PORT,
       di.BUYER_NAME,
       di.ROUTE_CODE,
       di.PRODUCER_NAME,
       di.IS_AGENT,
       di.OWNER_NAME,
       di.NOM_POS,
       di.OIL_TYPE
from detail_info di
group by di.BL_DATE, di.DIRECTION_CODE, di.DIRECTION, di.GR_DISTR_ID, di.OILVEHICLES_ID,
         di.VESSEL_NAME, di.VESSEL_IMO, di.DENSITY_COEFF, di.MTB_RATIO, di.BUYER_NAME,
         di.ROUTE_CODE, di.PRODUCER_NAME, di.IS_AGENT, di.OWNER_NAME, di.NOM_POS, di.OIL_TYPE;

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
comment on column v_shipment_aggr_data.NET2 is 'Масса, ASTM';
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
comment on column v_shipment_aggr_data.NOM_POS is 'Позиция (очередность погрузки) танкерной номинации';
comment on column v_shipment_aggr_data.OIL_TYPE is 'Тип нефти';

grant select on v_shipment_aggr_data to alpha, powerbi;
