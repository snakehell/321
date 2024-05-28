CREATE OR REPLACE VIEW v_linked_sikn AS
SELECT transshipment_act_positions.id                                       AS STORAGE_SH_ID,
       route_nodes.code                                                     AS SIKN_ID,
       shipping_documents.payment_assignment_number                         AS PAYORD,
       enlarged_directions.external_code                                    AS GRAND_DISTRICT_ID,
       transshipment_acts.date                                              AS SHIP_DATE,
       mtr.code                                                             AS MATERIAL_CODE,
       mtr.name                                                             AS MATERIAL_NAME
FROM transshipment_act_positions
         join transshipment_acts
              on transshipment_act_positions.act_id = transshipment_acts.id
         join plan_batches
              on transshipment_act_positions.plan_batch_id = plan_batches.id
         left join route_nodes
                   on plan_batches.departure_point_id = route_nodes.id
         left join shipping_documents
                   on plan_batches.shipping_document_id = shipping_documents.id
         left join sales_places
                   on plan_batches.sales_place_id = sales_places.id
         left join enlarged_directions
                   on sales_places.enlarged_direction_id = enlarged_directions.id
         left join  material_technical_resources mtr
                   on plan_batches.material_id = mtr.id
WHERE transshipment_acts.cargo_type = 'OIL'
  and not transshipment_act_positions.deleted
  and not plan_batches.deleted;

COMMENT ON VIEW v_linked_sikn IS 'Позиции акта с типом груза = Нефть и связанной с этой позицией плановой партией';
COMMENT ON COLUMN v_linked_sikn.STORAGE_SH_ID IS 'ID позиции акта';
COMMENT ON COLUMN v_linked_sikn.SIKN_ID IS 'Пункт отправления плановой партии (КССС-код)';
COMMENT ON COLUMN v_linked_sikn.PAYORD IS 'Номер ЗП';
COMMENT ON COLUMN v_linked_sikn.GRAND_DISTRICT_ID IS 'Укрупненное направление (внешний код)';
COMMENT ON COLUMN v_linked_sikn.SHIP_DATE IS 'Дата документа, к которому относится позиция';
COMMENT ON COLUMN v_linked_sikn.MATERIAL_CODE IS 'Материал (КССС-код)';
COMMENT ON COLUMN v_linked_sikn.MATERIAL_NAME IS 'Материал (название)';

GRANT SELECT ON v_linked_sikn TO alpha;
