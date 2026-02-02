-- Скорректировано отображение поля NET2:
-- раньше выводилась Масса нетто ASTM из дополнительных ЕИ позиции первичного документа, т, теперь Масса нетто ГОСТ из дополнительных ЕИ позиции первичного документа, т
create or replace view v_shipment_detail_data as
select r.code                                                                                       as ROUTE_ASKID,
       integration_status.status                                                                    as STATUS_SD,
       coalesce(acts_data.act_date, pb.shipping_period)                                             as BL_DATE,
       case
           when sc.code = 'DES' then 2
           when acts_data.act_date is null then 1
           else 0
       end                                                                                          as BLDATE_IS_PLAN_DATE,
       acts_data.act_id                                                                             as SHIPMENT_DOCID,
       acts_data.pos_id                                                                             as SHIPMENTCARD_ID,
       sp.code                                                                                      as DIR_ID,
       sp.name                                                                                      as DIRECTION,
       ed.external_code                                                                             as GR_DISTR_ID,
       t.id                                                                                         as OILVEHICLES_ID,
       tanker_name.name                                                                             as VESSEL_NAME,
       t.imo                                                                                        as VESSEL_IMO,
       acts_data.pos_value                                                                          as NET,
       position_amounts.ton_gross                                                                   as GROSS,
       position_amounts.ton                                                                         as NET2,
       position_amounts.bbl                                                                         as BBL,
       trunc(act_quality.density_20, 4)                                                             as DENSITY_COEFF,
       conversion_table_positions.kbbl                                                              as MTB_RATIO,
       loading_instruction_unload_points.id                                                         as DISTRICT_ID,
       loading_instruction_unload_points.destination                                                as UNLOAD_PORT,
       buyer.name                                                                                   as BUYER_NAME,
       buyer.code                                                                                   as BUYER_ID,
       ot.code                                                                                      as OIL_TYPE,
       act_quality.mass_fraction_chlorine_salts                                                     as SALT,
       act_quality.mass_fraction_water                                                              as WATER,
       act_quality.mass_fraction_sediments                                                          as IMPURITIES,
       act_quality.mass_fraction_sulfur                                                             as SULFUR,
       act_quality.mass_fraction_chlorine_salts_mg                                                  as CHLORINE_SALT_MD,
       producer.name                                                                                as PRODUCER_NAME,
       case when bo.plan_batch_type = 'AGENT_OIL' then 1 else 0 end                                 as IS_AGENT,
       sales_contract.code                                                                          as CONTRACT_SAPID,
       sales_contract.registry_number                                                               as CONTRACT_LAWNUM,
       position_codes.value                                                                         as SD_DLVRY_NUM,
       owner.name                                                                                   as OWNER,
       acts_data.act_type_id                                                                        as ACT_TYPE_ID,
       acts_data.act_type_name                                                                      as ACT_TYPE,
       acts_data.act_number                                                                         as ACT_NUMBER,
       acts_data.act_date                                                                           as ACT_DATE,
       acts_data.tankerload_id                                                                      as POSITION_ID
from plan_batches pb
         join business_operations bo
              on bo.id = pb.business_operation_id
         left join shipping_documents ship_docs
                   on ship_docs.id = pb.shipping_document_id
         left join routes r
                   on ship_docs.route_id = r.id
         left join contracts purchase_contract
                   on purchase_contract.id = pb.purchase_contract_id
         left join contracts sales_contract
                   on sales_contract.id = pb.sales_contract_id
         left join sales_places sp
                   on sp.id = pb.sales_place_id
         left join enlarged_directions ed
                   on sp.enlarged_direction_id = ed.id
         left join supply_conditions sc
                   on pb.supply_condition_id = sc.id
         left join lateral (select positions.id as pos_id,
                                   acts.tanker_id as tanker_id,
                                   acts.id as act_id,
                                   act_type.id as act_type_id,
                                   act_type.name as act_type_name,
                                   acts.number as act_number,
                                   acts.date as act_date,
                                   acts.approval_status_timestamp as act_approval_status,
                                   positions.value as pos_value,
                                   tp.id as pos_tankerload_position_id,
                                   tp.tankerload_id as tankerload_id
                            from transshipment_act_positions positions
                                     join transshipment_acts acts
                                          on acts.id = positions.act_id
                                     join transshipment_act_types act_type
                                          on act_type.id = acts.transshipment_act_type_id
                                     left join tankerload_positions tp
                                               on positions.tankerload_position_id = tp.id
                                                   and not tp.deleted
                            where positions.plan_batch_id = pb.id
                              and act_type.action_type <> 'COMMISSION_ACCEPTANCE'
                              and not positions.deleted
                              and not act_type.outside
                              and not exists(select 1
                                             from transshipment_act_positions next_positions
                                                      join transshipment_acts next_acts
                                                           on next_positions.act_id = next_acts.id
                                                      join transshipment_act_types next_act_type
                                                           on next_act_type.id = next_acts.transshipment_act_type_id
                                             where not next_positions.deleted
                                               and not next_act_type.outside
                                               and next_positions.previous_act_id = acts.id)
    ) acts_data on true
         left join lateral get_counterparty_data(sales_contract.customer_id, coalesce(acts_data.act_date, pb.shipping_period)) buyer on true
         left join lateral get_counterparty_data(pb.producer_id, coalesce(acts_data.act_date, pb.shipping_period)) producer on true
         left join lateral get_counterparty_data(purchase_contract.customer_id, coalesce(acts_data.act_date, pb.shipping_period)) owner on true
         left join tankers t
                   on acts_data.tanker_id = t.id
         left join (select p.act_id,
                           max(case when code = 'CONVERSION_TABLE_NUMBER' then string_value end)  as conversion_table_number,
                           max(case when code = 'DENSITY_20' then value end)                      as density_20,
                           max(case when code = 'MASS_FRACTION_WATER' then value end)             as mass_fraction_water,
                           max(case when code = 'MASS_FRACTION_SEDIMENTS' then value end)         as mass_fraction_sediments,
                           max(case when code = 'MASS_FRACTION_SULFUR' then value end)            as mass_fraction_sulfur,
                           max(case when code = 'MASS_FRACTION_CHLORINE_SALTS' then value end)    as mass_fraction_chlorine_salts,
                           max(case when code = 'MASS_FRACTION_CHLORINE_SALTS_MG' then value end) as mass_fraction_chlorine_salts_mg
                    from transshipment_act_volume_weight_recalc_params p
                    group by p.act_id) act_quality on act_quality.act_id = acts_data.act_id
         left join oil_density_mass_conversion_tables conversion_tables
                   on conversion_tables.code = act_quality.conversion_table_number
         left join oil_density_mass_conversion_table_positions conversion_table_positions
                   on conversion_table_positions.oil_density_mass_conversion_table_id = conversion_tables.id
                       and conversion_table_positions.density_20 = act_quality.density_20
         left join (select pa.position_id,
                           max(case when code = '388' then value end)  as ton_gross,
                           max(case when code = '122' then value end) as ton,
                           max(case when code = '267' then value end)  as bbl
                    from transshipment_act_position_amounts pa
                             join uoms u on pa.uom_id = u.id
                    group by pa.position_id) position_amounts on position_amounts.position_id = acts_data.pos_id
         left join oil_types ot
                   on ot.id = pb.oil_type_id
         left join transshipment_act_position_codes position_codes
                   on position_codes.position_id = acts_data.pos_id and position_codes.type = 'EXTERNAL'
         left join lateral (select min(position_statuses.status) as status
                            from (select distinct on (st.answered_entity_id) case when st.status = 'SUCCESS' then 1 else 0 end as status
                                  from transshipment_act_integration_request_statuses st
                                           join integration_requests ir on st.integration_request_id = ir.id
                                           join integration_request_entities ire on ir.id = ire.integration_request_id
                                      and ire.entity_id = st.entity_id
                                  where st.entity_id = acts_data.act_id::varchar
                                    and ire.entity_integration_version = acts_data.act_approval_status
                                    and ir.data_flow = 'ACTS'
                                    and st.answered_entity_id is not null
                                  order by st.answered_entity_id, ir.timestamp desc, st.timestamp desc) position_statuses
    ) integration_status on true
         left join lateral (select coalesce(unload_points.id, up.id)::varchar                    as id,
                                   coalesce(unload_points.destination, up.destination)::varchar  as destination
                            from tankerload_positions tps
                                     join tankerloads t
                                          on t.id = tps.tankerload_id
                                     left join loading_instruction_unload_points
                                               on tps.loading_instruction_id = loading_instruction_unload_points.loading_instruction_id
                                     left join unload_points
                                               on loading_instruction_unload_points.unload_point_id = unload_points.id
                                     left join unload_points up
                                               on t.unload_point_id = up.id
                            where tps.id = acts_data.pos_tankerload_position_id
                              and (loading_instruction_unload_points.bill_of_lading_number = tps.bill_of_lading_plan_number
                                or loading_instruction_unload_points.bill_of_lading_number is null)
                              and not tps.deleted
                            order by loading_instruction_unload_points.bill_of_lading_number nulls last
                            limit 1) loading_instruction_unload_points on true
         left join lateral (select tn.name
                            from tanker_names tn
                            where tn.tanker_id = t.id
                              and acts_data.act_date >= tn.since_date
                              and (acts_data.act_date <= tn.till_date
                                or tn.till_date is null)) tanker_name on true
where pb.cargo_type = 'OIL'
  and pb.readiness_status = 'COMPLETE'
  and bo.plan_batch_type <> 'PURCHASING_BATCH'
  and not pb.deleted;

comment on view v_shipment_detail_data is 'Для получения детализированных данных по отгрузкам';
comment on column v_shipment_detail_data.ROUTE_ASKID is 'Маршрут (код ТН)';
comment on column v_shipment_detail_data.STATUS_SD is 'Статус передачи в ИСУ ЛУКОЙЛ сбытовой поставки и последующих документов';
comment on column v_shipment_detail_data.BL_DATE is 'Дата отгрузки';
comment on column v_shipment_detail_data.BLDATE_IS_PLAN_DATE is 'Признак что дата отгрузки это дата плана, когда еще нет факта отгрузки';
comment on column v_shipment_detail_data.SHIPMENT_DOCID is 'ID акта';
comment on column v_shipment_detail_data.SHIPMENTCARD_ID is 'ID позиции акта';
comment on column v_shipment_detail_data.DIR_ID is 'Направление поставки (КССС-код)';
comment on column v_shipment_detail_data.DIRECTION is 'Направление поставки (название)';
comment on column v_shipment_detail_data.GR_DISTR_ID is 'ID укрупненного направления поставки';
comment on column v_shipment_detail_data.OILVEHICLES_ID is 'ID транспортного средства';
comment on column v_shipment_detail_data.VESSEL_NAME is 'Название транспортного средства';
comment on column v_shipment_detail_data.VESSEL_IMO is 'IMO транспортного средства';
comment on column v_shipment_detail_data.NET is 'Масса нетто, т';
comment on column v_shipment_detail_data.GROSS is 'Масса брутто, т';
comment on column v_shipment_detail_data.NET2 is 'Масса ASTM, т';
comment on column v_shipment_detail_data.BBL is 'Объем баррели';
comment on column v_shipment_detail_data.DENSITY_COEFF is 'Плотность нефти при 20 °C';
comment on column v_shipment_detail_data.MTB_RATIO is 'Коэффициент пересчета тонн в баррели';
comment on column v_shipment_detail_data.DISTRICT_ID is 'ID пункта разгрузки';
comment on column v_shipment_detail_data.UNLOAD_PORT is 'Пункт разгрузки';
comment on column v_shipment_detail_data.BUYER_NAME is 'Покупатель (название)';
comment on column v_shipment_detail_data.BUYER_ID is 'Покупатель (КССС-код)';
comment on column v_shipment_detail_data.OIL_TYPE is 'Тип нефти';
comment on column v_shipment_detail_data.SALT is 'Содержание солей (массовая доля), %';
comment on column v_shipment_detail_data.WATER is 'Содержание воды (массовая доля), %';
comment on column v_shipment_detail_data.IMPURITIES is 'Содержание механических примесей (массовая доля), %';
comment on column v_shipment_detail_data.SULFUR is 'Содержание серы (массовая доля), %';
comment on column v_shipment_detail_data.CHLORINE_SALT_MD is 'Содержание хлорсод. солей (массовая концентрация), мг/дм';
comment on column v_shipment_detail_data.PRODUCER_NAME is 'Производитель (название)';
comment on column v_shipment_detail_data.IS_AGENT is 'Признак агентской партии';
comment on column v_shipment_detail_data.CONTRACT_SAPID is 'Номер сбытового контракта';
comment on column v_shipment_detail_data.CONTRACT_LAWNUM is 'Реестровый номер сбытового контракта';
comment on column v_shipment_detail_data.SD_DLVRY_NUM is 'Номер сбытовой поставки';
comment on column v_shipment_detail_data.OWNER is 'Наименование контрагента из договора комиссии/приобретения';
comment on column v_shipment_detail_data.ACT_TYPE_ID is 'ID типа первичного документа';
comment on column v_shipment_detail_data.ACT_TYPE is 'Наименование типа первичного документа';
comment on column v_shipment_detail_data.ACT_NUMBER is 'Номер первичного документа';
comment on column v_shipment_detail_data.ACT_DATE is 'Дата первичного документа';
comment on column v_shipment_detail_data.POSITION_ID is 'ID танкерной номинации';

grant select on v_shipment_detail_data to alpha, powerbi;
