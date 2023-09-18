CREATE OR REPLACE VIEW v_processing_consignments_data AS
SELECT shipping_period                   AS M_Y,
       pb.id                             AS CON_ID,
       quantity_net                      AS CON_QUANTITY,
       pb.external_code                  AS BO_ID,
       purchase_contract.registry_number as PURCH_CONTRACT_NUM,
       NULL                              AS GR_DISTR_ID,
       producer.code                     AS PRODUCER_CODE,
       customer.code                     AS OWNER_CODE,
       sp.name                           AS DIRECTION,
       sp.code                           AS DIRECTION_CODE,
       material.code                    AS MATERIAL_CODE,
       material.name                    AS MATERIAL_NAME
FROM plan_batches pb
         JOIN business_operations bo ON bo.id = pb.business_operation_id
         LEFT JOIN material_technical_resources material ON material.id = pb.material_id
         LEFT JOIN contracts purchase_contract ON purchase_contract.id = pb.purchase_contract_id
         LEFT JOIN counterparties producer ON producer.id = pb.producer_id
         LEFT JOIN counterparties customer ON customer.id = pb.customer_id
         LEFT JOIN sales_places sp ON sp.id = pb.sales_place_id
WHERE pb.cargo_type IN ('OIL', 'GAS_CONDENSATE') AND bo.plan_batch_type = 'PURCHASING_BATCH' AND pb.readiness_status = 'COMPLETE';
