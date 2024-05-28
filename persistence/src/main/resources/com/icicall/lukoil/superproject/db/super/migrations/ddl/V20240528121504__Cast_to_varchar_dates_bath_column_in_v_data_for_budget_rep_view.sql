-- CAST TO VARCHAR DATES_BATH_COLUMN
DROP VIEW IF EXISTS v_data_for_budget_rep;

CREATE OR REPLACE VIEW v_data_for_budget_rep AS
SELECT pb.shipping_period            AS PERIOD,
       sp.name                       AS PORT_NAME,
       ed.external_code              AS PORT_GR_ID,
       tloads.loading_order_position AS POSITION,
       (CASE
           WHEN tloads.shipping_date_since IS NULL OR tloads.shipping_date_till IS NULL
               THEN '-'
           WHEN to_char(tloads.shipping_date_since, 'MM') = to_char(tloads.shipping_date_till, 'MM') AND to_char(tloads.shipping_date_since, 'YYYY') = to_char(tloads.shipping_date_till, 'YYYY')
               THEN to_char(tloads.shipping_date_since, 'dd') || '-' || to_char(tloads.shipping_date_till, 'dd.MM.YYYY')
           WHEN to_char(tloads.shipping_date_since, 'YYYY') = to_char(tloads.shipping_date_till, 'YYYY')
               THEN to_char(tloads.shipping_date_since, 'dd.MM') || '-' || to_char(tloads.shipping_date_till, 'dd.MM.YYYY')
           ELSE to_char(tloads.shipping_date_since, 'dd.MM.YYYY') || '-' || to_char(tloads.shipping_date_till, 'dd.MM.YYYY')
           END)::varchar             AS DATES_BATH,
       act.date                      AS DATE_OTGR,
       tanker_name.name              AS VESSEL_NAME,
       ot.name                       AS OIL_TYPE_NAME,
       customer.name                 AS BUYER_NAME,
       customer.code                 AS BUYER_CODE,
       oil_conv_table_pos.kbbl       AS CF,
       act_pos.value                 AS NET_WEIGHT,
       position_bbl.value            AS QUANTITY_BBL
FROM transshipment_acts act
         JOIN transshipment_act_positions act_pos ON act_pos.act_id = act.id
         JOIN transshipment_act_types act_type ON act_type.id = act.transshipment_act_type_id
         LEFT JOIN LATERAL (SELECT act_pos_amount.value
                            FROM transshipment_act_position_amounts act_pos_amount
                                     JOIN uoms u ON u.id = act_pos_amount.uom_id
                            WHERE act_pos_amount.position_id = act_pos.id
                              AND u.code = '267') position_bbl ON true
         JOIN plan_batches pb ON act_pos.plan_batch_id = pb.id
         LEFT JOIN oil_types ot ON ot.id = pb.oil_type_id
         LEFT JOIN sales_places sp ON sp.id = pb.sales_place_id
         LEFT JOIN enlarged_directions ed on ed.id = sp.enlarged_direction_id
         LEFT JOIN tankerload_positions t_pos ON t_pos.id = act_pos.tankerload_position_id
         LEFT JOIN tankerloads tloads ON t_pos.tankerload_id = tloads.id
         LEFT JOIN LATERAL (SELECT tn.name
                            FROM tanker_names tn
                            WHERE tn.tanker_id = act.tanker_id
                              AND act.date >= tn.since_date
                              AND (act.date <= tn.till_date
                                OR tn.till_date IS NULL)) tanker_name ON true
         LEFT JOIN contracts sales_contract ON sales_contract.id = pb.sales_contract_id
         LEFT JOIN counterparties customer ON customer.id = sales_contract.customer_id
         LEFT JOIN transshipment_act_volume_weight_recalc_params density20_params
                   ON density20_params.act_id = act.id AND density20_params.code = 'DENSITY_20'
         LEFT JOIN oil_density_mass_conversion_tables oil_conv_table
                   ON oil_conv_table.code = sales_contract.quantity_conversion_table
         LEFT JOIN oil_density_mass_conversion_table_positions oil_conv_table_pos
                   ON oil_conv_table_pos.oil_density_mass_conversion_table_id = oil_conv_table.id AND
                      oil_conv_table_pos.density_20 = density20_params.value
WHERE pb.cargo_type = 'OIL'
  AND NOT pb.deleted
  AND NOT act_type.outside
  AND NOT act_pos.deleted;

COMMENT ON VIEW v_data_for_budget_rep IS 'Для отчета Бюджет, стандартный вариант';
COMMENT ON COLUMN v_data_for_budget_rep.PERIOD IS 'Месяц поставки';
COMMENT ON COLUMN v_data_for_budget_rep.PORT_NAME IS 'Направление поставки (Название)';
COMMENT ON COLUMN v_data_for_budget_rep.PORT_GR_ID IS 'Уникальный идентификатор укрупненного направления поставки';
COMMENT ON COLUMN v_data_for_budget_rep.POSITION IS 'Позиция (очередность погрузки)';
COMMENT ON COLUMN v_data_for_budget_rep.DATES_BATH IS 'Даты позиции из номинации';
COMMENT ON COLUMN v_data_for_budget_rep.DATE_OTGR IS 'Дата отгрузки';
COMMENT ON COLUMN v_data_for_budget_rep.VESSEL_NAME IS 'Наименование транспортного средства';
COMMENT ON COLUMN v_data_for_budget_rep.OIL_TYPE_NAME IS 'Груз (Название)';
COMMENT ON COLUMN v_data_for_budget_rep.BUYER_NAME IS 'Покупатель (Название)';
COMMENT ON COLUMN v_data_for_budget_rep.BUYER_CODE IS 'Покупатель (КССС-код)';
COMMENT ON COLUMN v_data_for_budget_rep.CF IS 'Коэффициент пересчета тонн в баррели';
COMMENT ON COLUMN v_data_for_budget_rep.NET_WEIGHT IS 'Масса нетто, т';
COMMENT ON COLUMN v_data_for_budget_rep.QUANTITY_BBL IS 'Объем, баррели';

GRANT SELECT ON v_data_for_budget_rep TO alpha;
