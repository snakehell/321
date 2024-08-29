DROP VIEW IF EXISTS v_zp_data;

-- Добавлены поля SERVICE_PROVIDER_NAME и SERVICE_NAME
CREATE OR REPLACE VIEW v_zp_data AS
SELECT act.id                                                        AS DAAS_ID,
       act_pos.id                                                    AS SH_ID,
       service_provider.code                                         AS SERVICE_PROVIDER_CODE,
       service_provider.name                                         AS SERVICE_PROVIDER_NAME,
       service.code                                                  AS SERVICE_CODE,
       service.name                                                  AS SERVICE_NAME,
       transportation_data.tariff_rate                               AS TARIF_VALUE,
       curr.code                                                     AS CURRENCY_CODE,
       sd.payment_assignment_number                                  AS PAYMENT_ASSIGNMENT_NUMBER,
       transportation_data.service_serial_number                     as STAGE_SEQUENCE,
       route.name                                                    AS ROUTE_NAME,
       transportation_data.total_sum                                 AS BY_TARIF,
       transportation_data.quantity_in                               AS HEAD_QUANTITY,
       transportation_data.quantity_out                              AS FAKT,
       CASE WHEN t_order.compound_type IS NOT NULL THEN 1 ELSE 0 END AS ISMPCOMPOUND
FROM transshipment_acts act
         JOIN transshipment_act_positions act_pos ON act_pos.act_id = act.id
         JOIN transshipment_act_types act_type ON act_type.id = act.transshipment_act_type_id
         JOIN plan_batches pb ON act_pos.plan_batch_id = pb.id
         JOIN business_operations bo ON bo.id = pb.business_operation_id
         JOIN shipping_documents sd on sd.id = pb.shipping_document_id
         LEFT JOIN transportation_orders t_order on t_order.id = pb.transportation_order_id
         LEFT JOIN routes route ON route.id = sd.route_id
         LEFT JOIN LATERAL (
    SELECT os.service_provider_id,
           os.service_serial_number,
           sp.service_id,
           sp.currency_id,
           sp.total_sum,
           sp.quantity_in,
           sp.quantity_out,
           sp.tariff_rate
    FROM order_services os
             JOIN service_payments sp ON sp.order_service_id = os.id
    WHERE os.shipping_document_id = sd.id
    ) transportation_data ON TRUE
         LEFT JOIN counterparties service_provider ON service_provider.id = transportation_data.service_provider_id
         LEFT JOIN material_technical_resources service ON service.id = transportation_data.service_id
         LEFT JOIN currencies curr ON curr.id = transportation_data.currency_id
WHERE pb.cargo_type = 'OIL'
  AND NOT pb.deleted
  AND bo.transportable
  AND NOT act_type.outside
  AND NOT act_pos.deleted;

COMMENT ON VIEW v_zp_data IS 'Данные из заданий на платеж ТН';
COMMENT ON COLUMN v_zp_data.DAAS_ID IS 'ID акта';
COMMENT ON COLUMN v_zp_data.SH_ID IS 'ID позиции акта';
COMMENT ON COLUMN v_zp_data.SERVICE_PROVIDER_CODE IS 'КССС-код Кредитора';
COMMENT ON COLUMN v_zp_data.SERVICE_PROVIDER_NAME IS 'Название Кредитора';
COMMENT ON COLUMN v_zp_data.SERVICE_CODE IS 'КССС-код Услуги';
COMMENT ON COLUMN v_zp_data.SERVICE_NAME IS 'Название Услуги';
COMMENT ON COLUMN v_zp_data.TARIF_VALUE IS 'Тариф на тонну/км для УМН';
COMMENT ON COLUMN v_zp_data.CURRENCY_CODE IS 'КССС-код Валюты';
COMMENT ON COLUMN v_zp_data.PAYMENT_ASSIGNMENT_NUMBER IS 'Номер задания на платеж';
COMMENT ON COLUMN v_zp_data.STAGE_SEQUENCE IS 'Порядковый номер услуги в задании на платеж';
COMMENT ON COLUMN v_zp_data.ROUTE_NAME IS 'Наименование маршрута';
COMMENT ON COLUMN v_zp_data.BY_TARIF IS 'Сумма по тарифу для УМН';
COMMENT ON COLUMN v_zp_data.HEAD_QUANTITY IS 'Приём на УМН';
COMMENT ON COLUMN v_zp_data.FAKT IS 'Сдача на УМН';
COMMENT ON COLUMN v_zp_data.ISMPCOMPOUND IS 'Признак компаундирования';

GRANT SELECT ON v_zp_data TO alpha;
