drop view if exists v_linked_sikn;

-- Были добавлены изменения:
-- скорректированы условия для выбора позиции в STORAGE_SH_ID (тип акта != Прием на комиссию, в позиции указана партия с типом "Комиссионная нефть без транспортировки", указанная партия связана как дочерняя с агентской),
-- остальные поля выбираются по плановой партией, которая является родительской для пп из позиции
CREATE OR REPLACE VIEW v_linked_sikn AS
SELECT pos.id                                   AS STORAGE_SH_ID,
       parent_departure.code                    AS SIKN_ID,
       parent_sd.payment_assignment_number      AS PAYORD,
       parent_ed.external_code                  AS GRAND_DISTRICT_ID,
       parent_act.parent_act_date               AS SHIP_DATE,
       parent_mtr.code                          AS MATERIAL_CODE,
       parent_mtr.name                          AS MATERIAL_NAME
FROM transshipment_act_positions pos
    join transshipment_acts act
        on pos.act_id = act.id
    join transshipment_act_types act_type
        on act.transshipment_act_type_id = act_type.id
    join plan_batches child_pb
        on pos.plan_batch_id = child_pb.id
    join business_operations child_bo
        on child_pb.business_operation_id = child_bo.id
    join related_plan_batches rpb
        on child_pb.id = rpb.plan_batch_child_id
    join plan_batches parent_pb
        on rpb.plan_batch_parent_id = parent_pb.id
    left join route_nodes parent_departure
        on parent_pb.departure_point_id = parent_departure.id
    left join shipping_documents parent_sd
        on parent_pb.shipping_document_id = parent_sd.id
    left join sales_places parent_sp
        on parent_pb.sales_place_id = parent_sp.id
    left join enlarged_directions parent_ed
        on parent_sp.enlarged_direction_id = parent_ed.id
    left join material_technical_resources parent_mtr
        on parent_pb.material_id = parent_mtr.id
    left join lateral (select distinct parent_pb_act.date as parent_act_date
                        from transshipment_act_positions parent_pb_act_position
                            join transshipment_acts parent_pb_act
                                on parent_pb_act_position.act_id = parent_pb_act.id
                            join transshipment_act_types parent_pb_act_type
                                on parent_pb_act.transshipment_act_type_id = parent_pb_act_type.id
                            where parent_pb_act.cargo_type = 'OIL'
                                and parent_pb_act_type.action_type <> 'COMMISSION_ACCEPTANCE'
                                and not parent_pb_act_type.outside
                                and not parent_pb_act_position.deleted
                                and parent_pb_act_position.plan_batch_id = parent_pb.id
                                and not exists(select 1
                                                from transshipment_act_positions
                                                    join transshipment_acts
                                                        on transshipment_act_positions.act_id = transshipment_acts.id
                                                    join transshipment_act_types
                                                        on transshipment_acts.transshipment_act_type_id = transshipment_act_types.id
                                                where not transshipment_act_positions.deleted
                                                    and not transshipment_act_types.outside
                                                    and transshipment_act_positions.previous_act_id = parent_pb_act.id)) parent_act on true
where act.cargo_type = 'OIL'
    and act_type.action_type <> 'COMMISSION_ACCEPTANCE'
    and not exists(select 1
                    from transshipment_act_positions
                        join transshipment_acts
                            on transshipment_act_positions.act_id = transshipment_acts.id
                        join transshipment_act_types
                            on transshipment_acts.transshipment_act_type_id = transshipment_act_types.id
                    where not transshipment_act_positions.deleted
                        and not transshipment_act_types.outside
                        and transshipment_act_positions.previous_act_id = act.id)
    and not act_type.outside
    and not pos.deleted
    and child_bo.plan_batch_type = 'COMMISSION_OIL_WITHOUT_TRANSPORTATION';

COMMENT ON VIEW v_linked_sikn IS 'Позиции акта с типом груза = Нефть и связанной с этой позицией плановой партией';
COMMENT ON COLUMN v_linked_sikn.STORAGE_SH_ID IS 'ID позиции акта';
COMMENT ON COLUMN v_linked_sikn.SIKN_ID IS 'Пункт отправления плановой партии (КССС-код)';
COMMENT ON COLUMN v_linked_sikn.PAYORD IS 'Номер ЗП';
COMMENT ON COLUMN v_linked_sikn.GRAND_DISTRICT_ID IS 'Укрупненное направление (внешний код)';
COMMENT ON COLUMN v_linked_sikn.SHIP_DATE IS 'Дата документа, к которому относится позиция';
COMMENT ON COLUMN v_linked_sikn.MATERIAL_CODE IS 'Материал (КССС-код)';
COMMENT ON COLUMN v_linked_sikn.MATERIAL_NAME IS 'Материал (название)';

GRANT SELECT ON v_linked_sikn TO alpha;
