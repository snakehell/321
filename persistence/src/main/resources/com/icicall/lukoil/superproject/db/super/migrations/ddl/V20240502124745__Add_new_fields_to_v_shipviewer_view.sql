DROP VIEW IF EXISTS v_shipviewer;

-- Добавлена передача данных в полях S_STATUS2, KIND_NAME3_2, GRAND_DISTRICT_NAME, VGTD_GROSS, VGTD_NET, PGTD_GROSS, PGTD_NET;
-- Изменена передача данных поля ZP_NUMBER12_7 (Ранее передавался номер заказа. Теперь - номер ЗП)
create or replace view v_shipviewer as
select position.id                                                                      as SH_ID,
       acts.date                                                                        as S_DATE,
       owner.code                                                                       as OWNER,
       commitent.name                                                                   as COMMITENT,
       commitent.code                                                                   as SAPOWNERID,
       sp.name                                                                          as POINT_NAME,
       t.name_ru                                                                        as TANKER_NAME,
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
       tankerload_tankers.name                                                          as NOMIN_TANKER_NAME,
       tankerload.loading_order_position                                                as US_POS,
       producer.name                                                                    as RESOURCENAME,
       bo.code                                                                          as TYPEOILSTR,
       sd.code                                                                          as INCOTERMS2,
       unload_points.destinations                                                       as DIRECTNAME,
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
         left join tankers t on acts.tanker_id = t.id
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
         left join tankerloads tankerload on tp.tankerload_id = tankerload.id
         left join tankers tankerload_tankers on tankerload_tankers.id = tankerload.tanker_id
         left join counterparties producer on producer.id = pb.producer_id
         left join oil_types ot on ot.id = pb.oil_type_id
         left join supply_directions sd on sd.id = pb.supply_direction_id
         left join counterparties buyer on buyer.id = pb.customer_id
         left join lateral (
                select string_agg(text(sl.number), ', ') as names
                from subsoil_licences sl
                        join plan_batch_subsoil_tract_volumes pbstv on sl.tract_id = pbstv.subsoil_tract_id
                where pbstv.plan_batch_id = pb.id
         ) licences on true
         left join lateral (
                select string_agg(distinct unload_points.destination, ', ') as destinations
                from loading_instruction_unload_points
                        join unload_points on loading_instruction_unload_points.unload_point_id = unload_points.id
                where tp.loading_instruction_id = loading_instruction_unload_points.loading_instruction_id
        ) unload_points on true
        left join lateral (
                select sum(positions.gross_weight) as gross_sum,
                       sum(positions.net_weight) as net_sum
                from custom_cargo_declaration_positions positions
                where positions.custom_cargo_declaration_id = temporal_ccd.id
        ) temporal_ccd_volume on true
        left join lateral (
                select sum(positions.gross_weight) as gross_sum,
                       sum(positions.net_weight) as net_sum
                from custom_cargo_declaration_positions positions
                where positions.custom_cargo_declaration_id = ccd.id
        ) ccd_volume on true
where pb.cargo_type in ('OIL', 'GAS_CONDENSATE')
  and pb.readiness_status = 'COMPLETE'
  and bo.plan_batch_type <> 'PURCHASING_BATCH'
  and not pb.deleted;

COMMENT ON VIEW v_shipviewer IS 'Просмотр отгрузок';
COMMENT ON COLUMN v_shipviewer.SH_ID IS 'ID позиции акта';
COMMENT ON COLUMN v_shipviewer.S_DATE IS 'Дата документа';
COMMENT ON COLUMN v_shipviewer.OWNER IS 'Владелец';
COMMENT ON COLUMN v_shipviewer.COMMITENT IS 'Поставщик (название)';
COMMENT ON COLUMN v_shipviewer.SAPOWNERID IS 'Поставщик (КССС-код)';
COMMENT ON COLUMN v_shipviewer.POINT_NAME IS 'Направление поставки (название)';
COMMENT ON COLUMN v_shipviewer.TANKER_NAME IS 'Наименование танкера';
COMMENT ON COLUMN v_shipviewer.GROSS IS 'Масса брутто, т';
COMMENT ON COLUMN v_shipviewer.NET IS 'Масса нетто, т';
COMMENT ON COLUMN v_shipviewer.NET2 IS 'Масса ASTM, т';
COMMENT ON COLUMN v_shipviewer.S_STATUS2 IS 'Статус акта/коносамента';
COMMENT ON COLUMN v_shipviewer.CONTRACT12_1 IS 'Реестровый номер сбытового контракта (SD)';
COMMENT ON COLUMN v_shipviewer.DK_NUMBER12_2 IS 'Реестровый номер закупочного контракта (ММ)';
COMMENT ON COLUMN v_shipviewer.ODECLNUMBER12_3 IS 'Временная ГТД';
COMMENT ON COLUMN v_shipviewer.PDECLNUMBER12_4 IS 'Полная ГТД';
COMMENT ON COLUMN v_shipviewer.GTD_COMB12_5 IS 'Полная (временная) ГТД';
COMMENT ON COLUMN v_shipviewer.T_NUMBER12_6 IS 'Номер МП';
COMMENT ON COLUMN v_shipviewer.ZP_NUMBER12_7 IS 'Номер ЗП';
COMMENT ON COLUMN v_shipviewer.MP_ZP_COMB12_8 IS 'Номер МП (Номер ЗП)';
COMMENT ON COLUMN v_shipviewer.EXP_G_NAME3_1 IS 'Экспортный график';
COMMENT ON COLUMN v_shipviewer.KIND_NAME3_2 IS 'Тип документа';
COMMENT ON COLUMN v_shipviewer.RNAME3_3 IS 'Груз (название)';
COMMENT ON COLUMN v_shipviewer.ROUT_NAME3_4 IS 'Маршрут';
COMMENT ON COLUMN v_shipviewer.SAPPRODUCTID IS 'Груз (КССС-код)';
COMMENT ON COLUMN v_shipviewer.SAPNA IS 'Направление поставки (КССС-код)';
COMMENT ON COLUMN v_shipviewer.GRAND_DISTRICT_NAME IS 'Укрупненное направление';
COMMENT ON COLUMN v_shipviewer.SAPDKID IS 'Код закупочного контракта';
COMMENT ON COLUMN v_shipviewer.SAPCONTRACTID IS 'Код сбытового контракта';
COMMENT ON COLUMN v_shipviewer.KIND_ID IS 'Условие отгрузки (КССС-код)';
COMMENT ON COLUMN v_shipviewer.ISEXPPL IS 'Признак экспортной партии';
COMMENT ON COLUMN v_shipviewer.MONTH_YAR IS 'Год и месяц даты акта или коносамента';
COMMENT ON COLUMN v_shipviewer.S_CONFIRM IS 'ID партии';
COMMENT ON COLUMN v_shipviewer.T_ID IS 'ID заказа Транснефть';
COMMENT ON COLUMN v_shipviewer.CON_NUMBER IS 'Номер партии';
COMMENT ON COLUMN v_shipviewer.IS_NOT_ATN IS 'Не Акт ТН';
COMMENT ON COLUMN v_shipviewer.IS_AGENT IS 'Агентская отгрузка';
COMMENT ON COLUMN v_shipviewer.COUNTRY IS 'Страна назначения';
COMMENT ON COLUMN v_shipviewer.NOMIN_TANKER_NAME IS 'Танкер (название)';
COMMENT ON COLUMN v_shipviewer.US_POS IS 'Позиция номинации (очередность погрузки)';
COMMENT ON COLUMN v_shipviewer.RESOURCENAME IS 'Производитель (название)';
COMMENT ON COLUMN v_shipviewer.TYPEOILSTR IS 'Тип плановой партии';
COMMENT ON COLUMN v_shipviewer.INCOTERMS2 IS 'Инкотермс2';
COMMENT ON COLUMN v_shipviewer.DIRECTNAME IS 'Пункт разгрузки';
COMMENT ON COLUMN v_shipviewer.BBL_DAAS IS 'Объем баррели';
COMMENT ON COLUMN v_shipviewer.BUYER IS 'Покупатель (КССС-код)';
COMMENT ON COLUMN v_shipviewer.VGTD_GROSS IS 'Временная ГТД (брутто)';
COMMENT ON COLUMN v_shipviewer.VGTD_NET IS 'Временная ГТД (нетто)';
COMMENT ON COLUMN v_shipviewer.PGTD_GROSS IS 'Полная ГТД (брутто)';
COMMENT ON COLUMN v_shipviewer.PGTD_NET IS 'Полная ГТД (нетто)';
COMMENT ON COLUMN v_shipviewer.EXP_PL_PRIM IS 'Примечание';
COMMENT ON COLUMN v_shipviewer.OIL_TYPE_NAME IS 'Вид нефти';
COMMENT ON COLUMN v_shipviewer.LECENZED_ZONE_NAME IS 'Лицензионный участок';
COMMENT ON COLUMN v_shipviewer.PAYORDER IS 'Номер ЗП';

GRANT SELECT ON v_shipviewer TO alpha;
