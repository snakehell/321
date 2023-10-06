create or replace view v_shipment_detail_data as
select r.code                                       as ROUTE_ASKID,
       integration_status.status                    as STATUS_SD,
       coalesce(acts.date, pb.shipping_period)      as BL_DATE,
       case
           when sc.code = 'DES' then 2
           when acts.date is null then 1
           else 0
       end                                          as BLDATE_IS_PLAN_DATE,
       acts.id                                      as SHIPMENT_DOCID,
       positions.id                                 as SHIPMENTCARD_ID,
       sp.code                                      as DIR_ID,
       sp.name                                      as DIRECTION,
       null                                         as GR_DISTR_ID,
       t.id                                         as OILVEHICLES_ID,
       t.name_ru                                    as VESSEL_NAME,
       t.imo                                        as VESSEL_IMO,
       positions.value                              as NET,
       position_amounts.ton_gross                   as GROSS,
       position_amounts.ton_astm                    as NET2,
       position_amounts.bbl                         as BBL,
       act_quality.density_20                       as DENSITY_COEFF,
       conversion_table_positions.kbbl              as MTB_RATIO,
       null                                         as DISTRICT_ID,
       null                                         as UNLOAD_PORT,
       buyer.name                                   as BUYER_NAME,
       buyer.code                                   as BUYER_ID,
       ot.code                                      as OIL_TYPE,
       act_quality.mass_fraction_chlorine_salts     as SALT,
       act_quality.mass_fraction_water              as WATER,
       act_quality.mass_fraction_sediments          as IMPURITIES,
       act_quality.mass_fraction_sulfur             as SULFUR,
       act_quality.mass_fraction_chlorine_salts_mg  as CHLORINE_SALT_MD,
       producer.name                                as PRODUCER_NAME,
       bo.plan_batch_type = 'AGENT_OIL'             as IS_AGENT,
       sales_contract.code                          as CONTRACT_SAPID,
       sales_contract.registry_number               as CONTRACT_LAWNUM,
       position_codes.value                         as SD_DLVRY_NUM,
       owner.name                                   as OWNER,
       acts.date                                    as ACT_DATE
from plan_batches pb
    join business_operations bo on bo.id = pb.business_operation_id
    left join transshipment_act_positions positions on positions.plan_batch_id = pb.id and positions.deleted = false
    left join transshipment_acts acts on positions.act_id = acts.id
    left join transportation_orders tro on tro.id = pb.transportation_order_id
    left join routes r on tro.route_id = r.id
    left join contracts purchase_contract on purchase_contract.id = pb.purchase_contract_id
    left join contracts sales_contract on sales_contract.id = pb.sales_contract_id
    left join counterparties buyer on buyer.id = sales_contract.customer_id
    left join counterparties producer on producer.id = pb.producer_id
    left join counterparties owner on owner.id = purchase_contract.customer_id
    left join sales_places sp on sp.id = pb.sales_place_id
    left join supply_conditions sc on pb.supply_condition_id = sc.id
    left join tankers t on acts.tanker_id = t.id
    left join (
        select
            p.act_id,
            max(case when code = 'CONVERSION_TABLE_NUMBER' then string_value end) as conversion_table_number,
            max(case when code = 'DENSITY_20' then value end) as density_20,
            max(case when code = 'MASS_FRACTION_WATER' then value end) as mass_fraction_water,
            max(case when code = 'MASS_FRACTION_SEDIMENTS' then value end) as mass_fraction_sediments,
            max(case when code = 'MASS_FRACTION_SULFUR' then value end) as mass_fraction_sulfur,
            max(case when code = 'MASS_FRACTION_CHLORINE_SALTS' then value end) as mass_fraction_chlorine_salts,
            max(case when code = 'MASS_FRACTION_CHLORINE_SALTS_MG' then value end) as mass_fraction_chlorine_salts_mg
        from transshipment_act_volume_weight_recalc_params p
        group by p.act_id
    ) act_quality on act_quality.act_id = acts.id
    left join oil_density_mass_conversion_tables conversion_tables on conversion_tables.code = act_quality.conversion_table_number
    left join oil_density_mass_conversion_table_positions conversion_table_positions
           on conversion_table_positions.oil_density_mass_conversion_table_id = conversion_tables.id
               and conversion_table_positions.density_20 = act_quality.density_20
    left join (
        select
            pa.position_id,
            max(case when code = '388' then value end) as ton_gross,
            max(case when code = '2553' then value end) as ton_astm,
            max(case when code = '267' then value end) as bbl
        from transshipment_act_position_amounts pa
                 join uoms u on pa.uom_id = u.id
        group by pa.position_id
    ) position_amounts on position_amounts.position_id = positions.id
    left join oil_types ot on ot.id = pb.oil_type_id
    left join transshipment_act_position_codes position_codes
           on position_codes.position_id = positions.id and position_codes.type = 'EXTERNAL'
    left join lateral (
        select min(position_statuses.status) as status from (
            select distinct on (r.entity_id)
                r.entity_id, case when r.status > 0 then 0 else 1 end as status
            from responses r
                     join integration_requests ir on ir.id = r.message_id
                     join integration_request_entities e on e.integration_request_id = r.message_id
            where e.entity_id = acts.id::varchar
              and e.entity_integration_version = acts.approval_status_timestamp
              and ir.data_flow = 'ACTS'
            order by r.entity_id, ir.timestamp desc, r.message_timestamp desc
        ) position_statuses
    ) integration_status on true
where pb.cargo_type in ('OIL', 'GAS_CONDENSATE')
    and pb.readiness_status = 'COMPLETE'
    and bo.plan_batch_type <> 'PURCHASING_BATCH'
    and not pb.deleted;
