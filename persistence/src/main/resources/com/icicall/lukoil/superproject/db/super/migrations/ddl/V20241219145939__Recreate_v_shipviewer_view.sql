drop view if exists v_shipviewer;

--1. В поле s_date передается значение поля Дата поставки акта, если оно заполнено, в противном случае - дата документа.
--2. Реализовано ограничение - в представление передаются данные только по последнему документу в цепочке, не имеющего не удаленных не сторонних дочерних актов, и с типом документа отличным от "Прием на комиссию".
create or replace view v_shipviewer as
select position.id                                                                      as SH_ID,
       coalesce(acts.delivery_date, acts.date)                                          as S_DATE,
       owner.code                                                                       as OWNER,
       commitent.name                                                                   as COMMITENT,
       commitent.code                                                                   as SAPOWNERID,
       sp.name                                                                          as POINT_NAME,
       act_tanker_name.english_name                                                     as TANKER_NAME,
       position_amounts.ton_gross                                                       as GROSS,
       position.value                                                                   as NET,
       position_amounts.ton_astm                                                        as NET2,
       tp.tankerload_position_shipment_status                                           as S_STATUS2,
       sales_contract.registry_number                                                   as CONTRACT12_1,
       purchase_contract.registry_number                                                as DK_NUMBER12_2,
       temporal_ccd.external_number                                                     as ODECLNUMBER12_3,
       ccd.external_number                                                              as PDECLNUMBER12_4,
       coalesce(ccd.external_number, temporal_ccd.external_number)                      as GTD_COMB12_5,
       ship_docs.route_telegram_number                                                  as T_NUMBER12_6,
       ship_docs.payment_assignment_number                                              as ZP_NUMBER12_7,
       coalesce(ship_docs.route_telegram_number, ship_docs.payment_assignment_number)   as MP_ZP_COMB12_8,
       null::varchar                                                                    as EXP_G_NAME3_1,
       act_types.name                                                                   as KIND_NAME3_2,
       mtr.name                                                                         as RNAME3_3,
       r.name                                                                           as ROUT_NAME3_4,
       mtr.code                                                                         as SAPPRODUCTID,
       sp.code                                                                          as SAPNA,
       ed.name                                                                          as GRAND_DISTRICT_NAME,
       purchase_contract.code                                                           as SAPDKID,
       sales_contract.code                                                              as SAPCONTRACTID,
       sc.code                                                                          as KIND_ID,
       case when pb.market = 'EXPORT' then 1 else 0 end                                 as ISEXPPL,
       date_trunc('month', acts.date)                                                   as MONTH_YAR,
       pb.id                                                                            as S_CONFIRM,
       ship_docs.external_code                                                          as T_ID,
       pb.id                                                                            as CON_NUMBER,
       case when (carrier.code is null or carrier.code <> '2179') then 1 else 0 end     as IS_NOT_ATN,
       case when bo.plan_batch_type = 'AGENT_OIL' then 1 else 0 end                     as IS_AGENT,
       dest_countries.id                                                                as COUNTRY,
       tankerload_tanker_name.english_name                                              as NOMIN_TANKER_NAME,
       t.loading_order_position                                                         as US_POS,
       producer.name                                                                    as RESOURCENAME,
       bo.code                                                                          as TYPEOILSTR,
       sd.code                                                                          as INCOTERMS2,
       unload_points.destinations::varchar                                              as DIRECTNAME,
       position_amounts.bbl                                                             as BBL_DAAS,
       buyer.code                                                                       as BUYER,
       temporal_ccd_volume.gross_sum                                                    as VGTD_GROSS,
       temporal_ccd_volume.net_sum                                                      as VGTD_NET,
       ccd_volume.gross_sum                                                             as PGTD_GROSS,
       ccd_volume.net_sum                                                               as PGTD_NET,
       pb.note                                                                          as EXP_PL_PRIM,
       ot.name                                                                          as OIL_TYPE_NAME,
       licences.names::varchar                                                          as LECENZED_ZONE_NAME,
       ship_docs.payment_assignment_number                                              as PAYORDER
from plan_batches pb
         join business_operations bo on bo.id = pb.business_operation_id
         join transshipment_act_positions position on position.plan_batch_id = pb.id and position.deleted = false
         join transshipment_acts acts on position.act_id = acts.id
         join transshipment_act_types act_types on acts.transshipment_act_type_id = act_types.id
         join material_technical_resources mtr on mtr.id = acts.material_id
         join shipment_conditions sc on sc.id = acts.shipment_condition_id
         left join sales_places sp on sp.id = pb.sales_place_id
         left join enlarged_directions ed on sp.enlarged_direction_id = ed.id
         left join counterparties owner on owner.id = pb.resource_owner_id
         left join contracts purchase_contract on purchase_contract.id = pb.purchase_contract_id
         left join counterparties commitent on commitent.id = purchase_contract.customer_id
         left join custom_cargo_declarations temporal_ccd on temporal_ccd.id = pb.temporary_custom_declaration_id
         left join custom_cargo_declarations ccd on ccd.id = pb.ccd_id
         left join contracts sales_contract on sales_contract.id = pb.sales_contract_id
         left join shipping_documents ship_docs on ship_docs.id = pb.shipping_document_id
         left join (select pa.position_id,
                           max(case when code = '388' then value end)  as ton_gross,
                           max(case when code = '2553' then value end) as ton_astm,
                           max(case when code = '267' then value end)  as bbl
                    from transshipment_act_position_amounts pa
                             join uoms u on pa.uom_id = u.id
                    group by pa.position_id) position_amounts on position_amounts.position_id = position.id
         left join routes r on ship_docs.route_id = r.id
         left join transshipment_act_position_codes position_codes
                   on position_codes.position_id = position.id and position_codes.type = 'EXTERNAL'
         left join contracts transp_contracts on transp_contracts.id = pb.transportation_contract_id
         left join counterparties carrier on carrier.id = transp_contracts.customer_id
         left join countries dest_countries on dest_countries.id = pb.destination_country_id
         left join tankerload_positions tp on tp.id = position.tankerload_position_id
         left join tankerloads t on tp.tankerload_id = t.id
         left join counterparties producer on producer.id = pb.producer_id
         left join oil_types ot on ot.id = pb.oil_type_id
         left join supply_directions sd on sd.id = pb.supply_direction_id
         left join counterparties buyer on buyer.id = pb.customer_id
         left join lateral (select tn.english_name
                            from tanker_names tn
                            where tn.tanker_id = acts.tanker_id
                              and acts.date >= tn.since_date
                              and (acts.date <= tn.till_date
                                or tn.till_date is null)) act_tanker_name on true
         left join lateral (select tn.english_name
                            from tanker_names tn
                            where tn.tanker_id = t.tanker_id
                              and case
                                      when t.transferring then ((t.plan_batch_till + interval '1 month')::date -1)
                                      else t.shipping_date_till
                                      end >= tn.since_date
                              and (
                                        case
                                            when t.transferring then ((t.plan_batch_till + interval '1 month')::date -1)
                                            else t.shipping_date_till
                                            end <= tn.till_date
                                    or tn.till_date is null)) tankerload_tanker_name on true
         left join lateral (select string_agg(text(sl.number), ', ') as names
                            from subsoil_licences sl
                                     join plan_batch_subsoil_tract_volumes pbstv on sl.tract_id = pbstv.subsoil_tract_id
                            where pbstv.plan_batch_id = pb.id
                            ) licences on true
         left join lateral (select string_agg(distinct unload_points.destination, ', ') as destinations
                            from loading_instruction_unload_points
                                     join unload_points on loading_instruction_unload_points.unload_point_id = unload_points.id
                            where tp.loading_instruction_id = loading_instruction_unload_points.loading_instruction_id
                            ) unload_points on true
         left join lateral (select sum(positions.gross_weight) as gross_sum,
                                   sum(positions.net_weight) as net_sum
                            from custom_cargo_declaration_positions positions
                            where positions.custom_cargo_declaration_id = temporal_ccd.id
                            ) temporal_ccd_volume on true
         left join lateral (select sum(positions.gross_weight) as gross_sum,
                                   sum(positions.net_weight) as net_sum
                            from custom_cargo_declaration_positions positions
                            where positions.custom_cargo_declaration_id = ccd.id
                            ) ccd_volume on true
where pb.cargo_type in ('OIL', 'GAS_CONDENSATE')
  and pb.readiness_status = 'COMPLETE'
  and bo.plan_batch_type <> 'PURCHASING_BATCH'
  and tp.deleted is distinct from true
  and not pb.deleted
  and act_types.action_type <> 'COMMISSION_ACCEPTANCE'
  and not act_types.outside
  and not exists(select 1
                 from transshipment_act_positions next_positions
                          join transshipment_acts next_acts on next_positions.act_id = next_acts.id
                          join transshipment_act_types next_act_type on next_act_type.id = next_acts.transshipment_act_type_id
                 where not next_positions.deleted
                   and not next_act_type.outside
                   and next_positions.previous_act_id = acts.id);

comment on view v_shipviewer is 'Просмотр отгрузок';
comment on column v_shipviewer.SH_ID is 'ID позиции акта';
comment on column v_shipviewer.S_DATE is 'Дата документа';
comment on column v_shipviewer.OWNER is 'Владелец';
comment on column v_shipviewer.COMMITENT is 'Поставщик (название)';
comment on column v_shipviewer.SAPOWNERID is 'Поставщик (КССС-код)';
comment on column v_shipviewer.POINT_NAME is 'Направление поставки (название)';
comment on column v_shipviewer.TANKER_NAME is 'Наименование танкера';
comment on column v_shipviewer.GROSS is 'Масса брутто, т';
comment on column v_shipviewer.NET is 'Масса нетто, т';
comment on column v_shipviewer.NET2 is 'Масса ASTM, т';
comment on column v_shipviewer.S_STATUS2 is 'Статус акта/коносамента';
comment on column v_shipviewer.CONTRACT12_1 is 'Реестровый номер сбытового контракта (SD)';
comment on column v_shipviewer.DK_NUMBER12_2 is 'Реестровый номер закупочного контракта (ММ)';
comment on column v_shipviewer.ODECLNUMBER12_3 is 'Временная ГТД';
comment on column v_shipviewer.PDECLNUMBER12_4 is 'Полная ГТД';
comment on column v_shipviewer.GTD_COMB12_5 is 'Полная (временная) ГТД';
comment on column v_shipviewer.T_NUMBER12_6 is 'Номер МП';
comment on column v_shipviewer.ZP_NUMBER12_7 is 'Номер ЗП';
comment on column v_shipviewer.MP_ZP_COMB12_8 is 'Номер МП (Номер ЗП)';
comment on column v_shipviewer.EXP_G_NAME3_1 is 'Экспортный график';
comment on column v_shipviewer.KIND_NAME3_2 is 'Тип документа';
comment on column v_shipviewer.RNAME3_3 is 'Груз (название)';
comment on column v_shipviewer.ROUT_NAME3_4 is 'Маршрут';
comment on column v_shipviewer.SAPPRODUCTID is 'Груз (КССС-код)';
comment on column v_shipviewer.SAPNA is 'Направление поставки (КССС-код)';
comment on column v_shipviewer.GRAND_DISTRICT_NAME is 'Укрупненное направление';
comment on column v_shipviewer.SAPDKID is 'Код закупочного контракта';
comment on column v_shipviewer.SAPCONTRACTID is 'Код сбытового контракта';
comment on column v_shipviewer.KIND_ID is 'Условие отгрузки (КССС-код)';
comment on column v_shipviewer.ISEXPPL is 'Признак экспортной партии';
comment on column v_shipviewer.MONTH_YAR is 'Год и месяц даты акта или коносамента';
comment on column v_shipviewer.S_CONFIRM is 'ID партии';
comment on column v_shipviewer.T_ID is 'ID заказа Транснефть';
comment on column v_shipviewer.CON_NUMBER is 'Номер партии';
comment on column v_shipviewer.IS_NOT_ATN is 'Не Акт ТН';
comment on column v_shipviewer.IS_AGENT is 'Агентская отгрузка';
comment on column v_shipviewer.COUNTRY is 'Страна назначения';
comment on column v_shipviewer.NOMIN_TANKER_NAME is 'Танкер (название)';
comment on column v_shipviewer.US_POS is 'Позиция номинации (очередность погрузки)';
comment on column v_shipviewer.RESOURCENAME is 'Производитель (название)';
comment on column v_shipviewer.TYPEOILSTR is 'Тип плановой партии';
comment on column v_shipviewer.INCOTERMS2 is 'Инкотермс2';
comment on column v_shipviewer.DIRECTNAME is 'Пункт разгрузки';
comment on column v_shipviewer.BBL_DAAS is 'Объем баррели';
comment on column v_shipviewer.BUYER is 'Покупатель (КССС-код)';
comment on column v_shipviewer.VGTD_GROSS is 'Временная ГТД (брутто)';
comment on column v_shipviewer.VGTD_NET is 'Временная ГТД (нетто)';
comment on column v_shipviewer.PGTD_GROSS is 'Полная ГТД (брутто)';
comment on column v_shipviewer.PGTD_NET is 'Полная ГТД (нетто)';
comment on column v_shipviewer.EXP_PL_PRIM is 'Примечание';
comment on column v_shipviewer.OIL_TYPE_NAME is 'Вид нефти';
comment on column v_shipviewer.LECENZED_ZONE_NAME is 'Лицензионный участок';
comment on column v_shipviewer.PAYORDER is 'Номер ЗП';

grant select on v_shipviewer to alpha, powerbi;
