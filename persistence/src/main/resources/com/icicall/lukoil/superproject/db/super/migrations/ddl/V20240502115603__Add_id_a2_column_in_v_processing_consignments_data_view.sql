DROP VIEW IF EXISTS v_processing_consignments_data;

CREATE OR REPLACE VIEW v_processing_consignments_data AS
SELECT shipping_period                   AS M_Y,
       pb.id                             AS CON_ID,
       quantity_net                      AS CON_QUANTITY,
       pb.external_code                  AS S4_PLANBATCH_ID,
       purchase_contract.registry_number as PURCH_CONTRACT_NUM,
       ed.external_code                  AS GR_DISTR_ID,
       producer.code                     AS PRODUCER_CODE,
       producer.name                     AS PRODUCER_NAME,
       customer.code                     AS OWNER_CODE,
       customer.name                     AS OWNER_NAME,
       sp.name                           AS DIRECTION,
       sp.code                           AS DIRECTION_CODE,
       material.code                     AS MATERIAL_CODE,
       material.name                     AS MATERIAL_NAME
FROM plan_batches pb
         JOIN business_operations bo ON bo.id = pb.business_operation_id
         LEFT JOIN material_technical_resources material ON material.id = pb.material_id
         LEFT JOIN contracts purchase_contract ON purchase_contract.id = pb.purchase_contract_id
         LEFT JOIN counterparties producer ON producer.id = pb.producer_id
         LEFT JOIN counterparties customer ON customer.id = pb.customer_id
         LEFT JOIN sales_places sp ON sp.id = pb.sales_place_id
         LEFT JOIN enlarged_directions ed ON ed.id = sp.enlarged_direction_id
WHERE pb.cargo_type IN ('OIL', 'GAS_CONDENSATE')
  AND bo.plan_batch_type = 'PURCHASING_BATCH'
  AND pb.readiness_status = 'COMPLETE'
  AND NOT pb.deleted;

COMMENT ON VIEW v_processing_consignments_data IS 'Данные партий закупки сырья';
COMMENT ON COLUMN v_processing_consignments_data.M_Y IS 'Месяц поставки';
COMMENT ON COLUMN v_processing_consignments_data.CON_ID IS 'ID партии';
COMMENT ON COLUMN v_processing_consignments_data.CON_QUANTITY IS 'Объем, т';
COMMENT ON COLUMN v_processing_consignments_data.S4_PLANBATCH_ID IS 'код S/4HANA номинации';
COMMENT ON COLUMN v_processing_consignments_data.PURCH_CONTRACT_NUM IS 'Реестровый номер Закупочного контракта';
COMMENT ON COLUMN v_processing_consignments_data.GR_DISTR_ID IS 'ID A2 укрупненного направления';
COMMENT ON COLUMN v_processing_consignments_data.PRODUCER_CODE IS 'КССС-код Производителя';
COMMENT ON COLUMN v_processing_consignments_data.PRODUCER_NAME IS 'Наименование Производителя';
COMMENT ON COLUMN v_processing_consignments_data.OWNER_CODE IS 'КССС-код Владельца';
COMMENT ON COLUMN v_processing_consignments_data.OWNER_NAME IS 'Наименование Владельца';
COMMENT ON COLUMN v_processing_consignments_data.DIRECTION IS 'Направление поставки (название)';
COMMENT ON COLUMN v_processing_consignments_data.DIRECTION_CODE IS 'Направление поставки (КССС-код)';
COMMENT ON COLUMN v_processing_consignments_data.MATERIAL_CODE IS 'Груз (КССС-код)';
COMMENT ON COLUMN v_processing_consignments_data.MATERIAL_NAME IS 'Груз (название)';

GRANT SELECT ON v_processing_consignments_data TO alpha;
