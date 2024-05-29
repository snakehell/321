CREATE OR REPLACE VIEW v_daas_qtty AS
SELECT current_act.id                                                       AS ID,
       prev_act.id                                                          AS MASTER_DAAID,
       position.id                                                          AS SH_ID,
       transshipment_act_types.id                                           AS KINDID,
       transshipment_act_types.name                                         AS KINDNAME,
       current_act.number                                                   AS D_NUMBER,
       case
           when position.primary_position = false
               then current_act.number
           end                                                              AS D_NUMBER_ORIGINAL,
       position_uom.code                                                    AS MEASURE_ID,
       current_act.date                                                     AS D_DATE,
       position_amount.gross_value                                          AS GROSS_REST,
       position.value                                                       AS NET_REST,
       act_weight_recalc_param.density_val                                  AS DENSITY,
       act_weight_recalc_param.water_val                                    AS WATER,
       act_weight_recalc_param.ch_salt_val                                  AS SALT,
       act_weight_recalc_param.sedim_val                                    AS IMPURITIES,
       act_weight_recalc_param.ch_salt_val                                  AS CHLORINE_SALT,
       act_weight_recalc_param.sulfur_val                                   AS SULFUR,
       position_amount.gost_value                                           AS NET2_REST,
       act_weight_recalc_param.ch_salt_mg_val                               AS CHLORINE_SALT_MD,
       additional_docs.quality_doc_number::varchar                          AS QUALITY_PASS_NUM,
       case
           when current_act.tanker_id is not null
               then tanker_name.name
           else current_act.vehicle_number end                              AS TANK_NUM,
       case
           when position.primary_position = false
               then 1
           else 0 end                                                       AS ISREF,
       case
           when exists(select 1
                       from shipping_document_integration_request_statuses
                                join integration_requests
                                     on shipping_document_integration_request_statuses.integration_request_id = integration_requests.id
                       where integration_requests.data_flow = 'FREIGHT_COSTS'
                         and shipping_document_integration_request_statuses.status = 'POSTED'
                         and shipping_document_integration_request_statuses.entity_id = shipping_documents.id::text)
               then 1
           else 0 end                                                       AS ISAKTTNCLOSED,
       current_act.value                                                    AS NET,
       case
           when current_act_uom.code = '2553'
               then current_act.value
           end                                                              AS ASTM,
       acts_amount.gross_value                                              AS GROSS,
       acts_amount.barrel_value                                             AS BBL,
       prev_acts_bar_amount.value                                           AS BBL_PD,
       plan_batches.quantity_net                                            AS MM_DELIVERY_QUANTITY,
       plan_batches.external_code                                           AS SAP_PART2_NUMBER,
       case
           when act_positions_counter.position_count > 1
               then 1
           else 0 end                                                       AS IS_DIVIDED,
       position_amount.barrel_value                                         AS BBL_REST
FROM transshipment_act_positions position
         join transshipment_acts current_act
              on position.act_id = current_act.id
         join uoms position_uom
              on position.uom_id = position_uom.id
         join transshipment_act_types
              on current_act.transshipment_act_type_id = transshipment_act_types.id
         join uoms current_act_uom
              on current_act.uom_id = current_act_uom.id
         left join transshipment_acts prev_act
              on position.previous_act_id = prev_act.id
         left join tankers
              on current_act.tanker_id = tankers.id
         left join plan_batches
              on position.plan_batch_id = plan_batches.id and not plan_batches.deleted
         left join shipping_documents
              on plan_batches.id = shipping_documents.plan_batch_id
         left join (select max(case when pos_amounts_uom.code = '388' then pos_amounts.value end) as gross_value,
                           max(case when pos_amounts_uom.code = '122' then pos_amounts.value end) as gost_value,
                           max(case when pos_amounts_uom.code = '267' then pos_amounts.value end) as barrel_value,
                           pos_amounts.position_id
                    from transshipment_act_position_amounts pos_amounts
                             join uoms pos_amounts_uom
                                  on pos_amounts.uom_id = pos_amounts_uom.id
                    group by pos_amounts.position_id) position_amount
              on position.id = position_amount.position_id
         left join (select recalc_params.act_id,
                           max(case when code = 'DENSITY_20' then value end) as density_val,
                           max(case when code = 'MASS_FRACTION_WATER' then value end) as water_val,
                           max(case when code = 'MASS_FRACTION_CHLORINE_SALTS' then value end) as ch_salt_val,
                           max(case when code = 'MASS_FRACTION_SEDIMENTS' then value end) as sedim_val,
                           max(case when code = 'MASS_FRACTION_SULFUR' then value end) as sulfur_val,
                           max(case when code = 'MASS_FRACTION_CHLORINE_SALTS_MG' then value end) as ch_salt_mg_val
                    from transshipment_act_volume_weight_recalc_params recalc_params
                    group by recalc_params.act_id) act_weight_recalc_param
              on current_act.id = act_weight_recalc_param.act_id
         left join (select act_amount.transshipment_act_id,
                           max(case when code = '388' then value end) as gross_value,
                           max(case when code = '267' then value end) as barrel_value
                    from transshipment_act_amounts act_amount
                             join uoms act_amount_uoms
                                  on act_amount.uom_id = act_amount_uoms.id
                    group by act_amount.transshipment_act_id) acts_amount
              on current_act.id = acts_amount.transshipment_act_id
         left join transshipment_act_amounts prev_acts_bar_amount
              on prev_acts_bar_amount.transshipment_act_id = prev_act.id
                    and prev_acts_bar_amount.uom_id in (select id from uoms where uoms.code = '267')
         left join lateral (select tanker_names.name
                            from tanker_names
                            where tanker_names.tanker_id = current_act.tanker_id
                            order by tanker_names.till_date desc
                            limit 1) tanker_name on true
         left join lateral (select string_agg(transshipment_act_additional_docs.number, ', ') as quality_doc_number
                            from transshipment_act_additional_docs
                            where type = 'QUALITY_CERTIFICATE'
                                 and current_act.id = transshipment_act_additional_docs.act_id) additional_docs on true
         left join lateral (select count(act_positions.id) as position_count
                            from transshipment_act_positions act_positions
                            where current_act.id = act_positions.act_id
                                 and not act_positions.deleted) act_positions_counter on true
WHERE current_act.cargo_type = 'OIL' and position.deleted = false;

COMMENT ON VIEW v_daas_qtty IS 'Позиции актов с типом груза "Нефть';
COMMENT ON COLUMN v_daas_qtty.ID IS 'ID акта';
COMMENT ON COLUMN v_daas_qtty.MASTER_DAAID IS 'ID предыдущего акта';
COMMENT ON COLUMN v_daas_qtty.SH_ID IS 'ID позиции акта';
COMMENT ON COLUMN v_daas_qtty.KINDID IS 'ID типа документа';
COMMENT ON COLUMN v_daas_qtty.KINDNAME IS 'Наименование типа документа';
COMMENT ON COLUMN v_daas_qtty.D_NUMBER IS 'Номер документа';
COMMENT ON COLUMN v_daas_qtty.D_NUMBER_ORIGINAL IS 'Номер документа, если позиция не обладает признаком "Основной", иначе NULL';
COMMENT ON COLUMN v_daas_qtty.MEASURE_ID IS 'Единица измерения веса (КССС-код)';
COMMENT ON COLUMN v_daas_qtty.D_DATE IS 'Дата документа';
COMMENT ON COLUMN v_daas_qtty.GROSS_REST IS 'Масса брутто, т позиции акта';
COMMENT ON COLUMN v_daas_qtty.NET_REST IS 'Масса нетто, т позиции акта';
COMMENT ON COLUMN v_daas_qtty.DENSITY IS 'Плотность нефти при 20 °C';
COMMENT ON COLUMN v_daas_qtty.WATER IS 'Содержание воды (массовая доля), %';
COMMENT ON COLUMN v_daas_qtty.SALT IS 'Содержание солей (массовая доля), %';
COMMENT ON COLUMN v_daas_qtty.IMPURITIES IS 'Содержание механических примесей (массовая доля), %';
COMMENT ON COLUMN v_daas_qtty.CHLORINE_SALT IS 'Содержание солей (массовая доля), %';
COMMENT ON COLUMN v_daas_qtty.SULFUR IS 'Содержание серы (массовая доля), %';
COMMENT ON COLUMN v_daas_qtty.NET2_REST IS 'Масса нетто ГОСТ, т позиции акта';
COMMENT ON COLUMN v_daas_qtty.CHLORINE_SALT_MD IS 'Содержание хлорсод. солей (массовая концентрация), мг/дм³';
COMMENT ON COLUMN v_daas_qtty.QUALITY_PASS_NUM IS 'Номер паспорта качества';
COMMENT ON COLUMN v_daas_qtty.TANK_NUM IS 'Транспортное средство';
COMMENT ON COLUMN v_daas_qtty.ISREF IS 'Если позиция не обладает признаком "Основной" = 1, иначе = 0';
COMMENT ON COLUMN v_daas_qtty.ISAKTTNCLOSED IS 'Если по связанной плановой партии были отправлены фрахтовые расходы = 1, иначе = 0';
COMMENT ON COLUMN v_daas_qtty.NET IS 'Масса акта, т';
COMMENT ON COLUMN v_daas_qtty.ASTM IS 'Масса ASTM акта';
COMMENT ON COLUMN v_daas_qtty.GROSS IS 'Масса брутто, т акта';
COMMENT ON COLUMN v_daas_qtty.BBL IS 'Объем акта, баррели';
COMMENT ON COLUMN v_daas_qtty.BBL_PD IS 'Объем предыдущего документа, баррели';
COMMENT ON COLUMN v_daas_qtty.MM_DELIVERY_QUANTITY IS 'Масса нетто, т плановой партии';
COMMENT ON COLUMN v_daas_qtty.SAP_PART2_NUMBER IS 'Номер документа из ответного сообщения';
COMMENT ON COLUMN v_daas_qtty.IS_DIVIDED IS 'Если у акта больше 1 позиции = 1, иначе = 0';
COMMENT ON COLUMN v_daas_qtty.BBL_REST IS 'Объем позиции акта, баррели';

GRANT SELECT ON v_daas_qtty TO alpha;
