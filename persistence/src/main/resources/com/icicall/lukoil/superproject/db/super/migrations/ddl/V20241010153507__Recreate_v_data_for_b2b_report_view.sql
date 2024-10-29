drop view if exists v_data_for_b2b_report;

--Изменена логика формирования данных, отображаются на основе танкерных номинаций (раньше на основе позиций актов).
--Изменена логика заполнения полей PERIOD, PORT_NAME, POSITION, UNLOAD_PORT, VESSEL.
--Исключены позиции актов с агентскими плановыми партиями, удаленные позиции актов и сторонние акты.
create or replace view v_data_for_b2b_report as
select tap.id                                                                                                                                   as SH_ID,
       t.id                                                                                                                                     as NOM_ID,
       rn.code                                                                                                                                  as PORT_CODE,
       date_trunc('month', coalesce(ta.date, t.plan_batch_till))::date                                                                          as PERIOD,
       coalesce(rn.english_name, rn.name)                                                                                                       as PORT_NAME,
       tanker_names.tanker_name_english                                                                                                         as VESSEL,
       ta.date                                                                                                                                  as BLDATE,
       case when t.berth is null then concat(to_char(t.shipping_date_since,'DD') || '-' || to_char(t.shipping_date_till,'DD'))
            else concat(to_char(t.shipping_date_since,'DD') || '-' || to_char(t.shipping_date_till,'DD') ||' (' ||t.berth||')') end::varchar    as POSITION,
       case when tp.loading_instruction_id is null then u.destination else up.destinations end                                                  as UNLOAD_PORT,
       c.name                                                                                                                                   as BUYER_NAME,
       ot.name                                                                                                                                  as OIL_TYPE_NAME,
       tap.value                                                                                                                                as QUANTITY_FACT_NET,
       tapa.value                                                                                                                               as QUANTITY_BBL
from tankerloads t
         join route_nodes rn
             on t.departure_point_id = rn.id
         left join tankerload_positions tp
             on t.id = tp.tankerload_id
         left join transshipment_act_positions tap
             on tap.tankerload_position_id = tp.id
                 and not tap.deleted
         left join transshipment_acts ta
             on ta.id = tap.act_id
         left join transshipment_act_types tat
             on ta.transshipment_act_type_id = tat.id
         left join unload_points u
             on u.id = t.unload_point_id
         left join plan_batches pb
             on tap.plan_batch_id = pb.id
         left join business_operations bo
             on pb.business_operation_id = bo.id
         left join oil_types ot
             on pb.oil_type_id = ot.id
         left join counterparties c
             on pb.customer_id = c.id
         left join transshipment_act_position_amounts tapa
             on tapa.position_id = tap.id
                 and tapa.uom_id = (select u.id
                                    from uoms u
                                    where u.code = '267')
         left join lateral (select tn.english_name as tanker_name_english
                            from tanker_names tn
                            where tn.tanker_id = t.tanker_id
                              and case
                                      when t.transferring then ((t.plan_batch_till + interval '1 month')::date -1)
                                      else t.shipping_date_till
                                      end >= tn.since_date
                              and (case
                                      when t.transferring then ((t.plan_batch_till + interval '1 month')::date -1)
                                      else t.shipping_date_till
                                      end <= tn.till_date
                                      or tn.till_date is null)) tanker_names on true
         left join lateral (select string_agg(distinct unload_points.destination, ', ')::varchar as destinations
                            from loading_instruction_unload_points liup
                                     join unload_points
                                          on liup.unload_point_id = unload_points.id
                            where tp.loading_instruction_id = liup.loading_instruction_id) up on true
where t.cargo_type ='OIL'
    and not t.deleted
    and bo.plan_batch_type is distinct from 'AGENT_OIL'
    and tat.outside is distinct from true;

comment on view v_data_for_b2b_report is 'Для получения детализированных данных по танкерным номинациям';
comment on column v_data_for_b2b_report.SH_ID is 'ID позиции акта';
comment on column v_data_for_b2b_report.NOM_ID is 'ID танкерной номинации';
comment on column v_data_for_b2b_report.PORT_CODE is 'КССС код порта танкерной номинации';
comment on column v_data_for_b2b_report.PERIOD is 'Период';
comment on column v_data_for_b2b_report.PORT_NAME is 'Название порта танкерной номинации';
comment on column v_data_for_b2b_report.VESSEL is 'Название транспортного средства';
comment on column v_data_for_b2b_report.BLDATE is 'Дата первичного документа';
comment on column v_data_for_b2b_report.POSITION is 'Позиция в порту';
comment on column v_data_for_b2b_report.UNLOAD_PORT is 'Пункты разгрузки';
comment on column v_data_for_b2b_report.BUYER_NAME is 'Покупатель (название)';
comment on column v_data_for_b2b_report.OIL_TYPE_NAME is 'Тип нефти';
comment on column v_data_for_b2b_report.QUANTITY_FACT_NET is 'Масса нетто, т';
comment on column v_data_for_b2b_report.QUANTITY_BBL is 'Объем, баррели';

grant select on v_data_for_b2b_report to alpha;
