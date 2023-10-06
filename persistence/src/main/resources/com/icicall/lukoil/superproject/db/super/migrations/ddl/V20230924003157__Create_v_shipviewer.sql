create or replace view v_shipviewer as
select position.id                                      as SH_ID,
       acts.date                                        as S_DATE,
       owner.code                                       as OWNER,
       commitent.name                                   as COMMITENT,
       commitent.code                                   as SAPOWNERID,
       sp.name                                          as POINT_NAME,
       t.name_ru                                        as TANKER_NAME,
       position_amounts.ton_gross                       as GROSS,
       position.value                                   as NET,
       position_amounts.ton_astm                        as NET2,
       null                                             as S_STATUS2,
       sales_contract.registry_number                   as CONTRACT12_1,
       purchase_contract.registry_number                as DK_NUMBER12_2,
       temporal_ccd.external_number                     as ODECLNUMBER12_3,
       ccd.external_number                              as PDECLNUMBER12_4,
       coalesce(ccd.external_number, temporal_ccd.external_number)  as GTD_COMB12_5,
       tro.route_telegram_number                        as T_NUMBER12_6,
       tro.number                                       as ZP_NUMBER12_7,
       coalesce(tro.route_telegram_number, tro.payment_assignment_number)   as MP_ZP_COMB12_8,
       null                                             as EXP_G_NAME3_1,
       null                                             as KIND_NAME3_2,
       mtr.name                                         as RNAME3_3,
       r.name                                           as ROUT_NAME3_4,
       mtr.code                                         as SAPPRODUCTID,
       sp.code                                          as SAPNA,
       null                                             as GRAND_DISTRICT_NAME,
       purchase_contract.code                           as SAPDKID,
       sales_contract.code                              as SAPCONTRACTID,
       sc.code                                          as KIND_ID,
       pb.market = 'EXPORT'                             as ISEXPPL,
       date_trunc('month', acts.date)                   as MONTH_YAR,
       pb.id                                            as S_CONFIRM,
       tro.external_code                                as T_ID,
       pb.id                                            as CON_NUMBER,
       (carrier.code is null or carrier.code <> '2179') as IS_NOT_ATN,
       bo.plan_batch_type = 'AGENT_OIL'                 as IS_AGENT,
       dest_countries.id                                as COUNTRY,
       tankerload_tankers.name                          as NOMIN_TANKER_NAME,
       tankerload.loading_order_position                as US_POS,
       producer.name                                    as RESOURCENAME,
       bo.code                                          as TYPEOILSTR,
       sd.code                                          as INCOTERMS2,
       tankerload_dest_node.code                        as DIRECTNAME,
       position_amounts.bbl                             as BBL_DAAS,
       buyer.code                                       as BUYER,
       null                                             as VGTD_GROSS,
       null                                             as VGTD_NET,
       null                                             as PGTD_GROSS,
       null                                             as PGTD_NET,
       pb.note                                          as EXP_PL_PRIM,
       ot.name                                          as OIL_TYPE_NAME,
       licences.names                                   as LECENZED_ZONE_NAME,
       tro.payment_assignment_number                    as PAYORDER
from plan_batches pb
    join business_operations bo on bo.id = pb.business_operation_id
    join transshipment_act_positions position on position.plan_batch_id = pb.id and position.deleted = false
    join transshipment_acts acts on position.act_id = acts.id
    join material_technical_resources mtr on mtr.id = acts.material_id
    join shipment_conditions sc on sc.id = acts.shipment_condition_id
    left join sales_places sp on sp.id = pb.sales_place_id
    left join counterparties owner on owner.id = pb.resource_owner_id
    left join contracts purchase_contract on purchase_contract.id = pb.purchase_contract_id
    left join counterparties commitent on commitent.id = purchase_contract.customer_id
    left join custom_cargo_declarations temporal_ccd on temporal_ccd.id = pb.temporary_custom_declaration_id
    left join custom_cargo_declarations ccd on ccd.id = pb.ccd_id
    left join contracts sales_contract on sales_contract.id = pb.sales_contract_id
    left join transportation_orders tro on tro.id = pb.transportation_order_id
    left join tankers t on acts.tanker_id = t.id
    left join (
        select
            pa.position_id,
            max(case when code = '388' then value end) as ton_gross,
            max(case when code = '2553' then value end) as ton_astm,
            max(case when code = '267' then value end) as bbl
        from transshipment_act_position_amounts pa
                 join uoms u on pa.uom_id = u.id
        group by pa.position_id
    ) position_amounts on position_amounts.position_id = position.id
    left join routes r on tro.route_id = r.id
    left join transshipment_act_position_codes position_codes
           on position_codes.position_id = position.id and position_codes.type = 'EXTERNAL'
    left join contracts transp_contracts on transp_contracts.id = pb.transportation_contract_id
    left join counterparties carrier on carrier.id = transp_contracts.customer_id
    left join countries dest_countries on dest_countries.id = pb.destination_country_id
    left join tankerload_positions tp on tp.id = position.tankerload_position_id
    left join tankerloads tankerload on tp.tankerload_id = tankerload.id
    left join tankers tankerload_tankers on tankerload_tankers.id = tankerload.tanker_id
    left join counterparties producer on producer.id = pb.producer_id
    left join oil_types ot on ot.id = pb.oil_type_id
    left join supply_directions sd on sd.id = pb.supply_direction_id
    left join route_nodes tankerload_dest_node on tankerload_dest_node.id = tankerload.destination_point_id
    left join counterparties buyer on buyer.id = pb.customer_id
    left join lateral (
        select string_agg(text(sl.number), ', ') as names
        from subsoil_licences sl
                 join plan_batch_subsoil_tract_volumes pbstv on sl.tract_id = pbstv.subsoil_tract_id
        where pbstv.plan_batch_id = pb.id
    ) licences on true
where pb.cargo_type in ('OIL', 'GAS_CONDENSATE')
    and pb.readiness_status = 'COMPLETE'
    and bo.plan_batch_type <> 'PURCHASING_BATCH'
    and not pb.deleted;
