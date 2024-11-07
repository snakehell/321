drop view if exists v_data_for_budget_rep;

--Для подтаблицы по плановым партиям добавлены данные с типом "Комиссионная нефть без транспортировки", условием отгрузки "Морской транспорт" и условием поставки, отличным от FOB.
create or replace view v_data_for_budget_rep as
with tankerload_info as
         (select t.shipping_date_since                                                                                                                   as NOM_LAYCANMIN,
                 date_trunc('month', coalesce(ta.date, t.plan_batch_till))::date                                                                         as PERIOD,
                 rn.english_name                                                                                                                         as PORT_NAME,
                 case when rn.code = '19951' then '3097717'
                      when rn.code = '12832' then '3097747'
                      else string_agg(distinct ed.external_code::varchar, ', ') end::varchar                                                             as PORT_GR_ID,
                 regexp_replace(t.loading_order_position, '[\D]', '', 'g')::varchar                                                                      as POSITION,
                 case when t.berth is null then concat(to_char(t.shipping_date_since,'DD') || '-' || to_char(t.shipping_date_till,'DD'))
                      else concat(to_char(t.shipping_date_since,'DD') || '-' || to_char(t.shipping_date_till,'DD') ||' (' ||t.berth||')') end::varchar   as DATES_BATH,
                 ta.date                                                                                                                                 as DATE_OTGR,
                 tanker_names.tanker_name_english                                                                                                        as VESSEL_NAME,
                 case when count(distinct ot.name) > 1 then '*'
                      else min(ot.name) end::varchar                                                                                                     as OIL_TYPE_NAME,
                 c.name                                                                                                                                  as BUYER_NAME,
                 c.code                                                                                                                                  as BUYER_ID,
                 coalesce(sum(tap.value), t.planned_gross_loading_volume)                                                                                as NET_WEIGHT,
                 sum(position_bbl.value)                                                                                                                 as QUANTITY_BBL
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
                   left join plan_batches pb
                             on tap.plan_batch_id = pb.id
                   left join sales_places sp
                             on pb.sales_place_id = sp.id
                   left join enlarged_directions ed
                             on sp.enlarged_direction_id = ed.id
                   left join oil_types ot
                             on ot.id = pb.oil_type_id
                   left join counterparties c
                             on pb.customer_id = c.id
                   left join lateral (select tn.english_name as tanker_name_english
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
                                              or tn.till_date is null)) tanker_names on true
                   left join lateral (select tapa.value
                                      from transshipment_act_position_amounts tapa
                                      where tapa.position_id = tap.id
                                        and tapa.uom_id = (select u.id
                                                           from uoms u
                                                           where u.code = '267')) position_bbl on true

          where t.cargo_type = 'OIL' and not t.deleted
          group by t.id, rn.id, tanker_names.tanker_name_english, c.id, ta.date),
     plan_batch_info as (select position_info.act_date                  as ACT_DATE,
                                sp.english_name                         as PORT_NAME,
                                ed.external_code::varchar               as PORT_GR_ID,
                                ot.name                                 as OIL_TYPE_NAME,
                                c.code                                  as BUYER_ID,
                                c.name                                  as BUYER_NAME,
                                sum(pb.quantity_net)                    as NET_WEIGHT,
                                sum(position_info.value)                as QUANTITY_BBL
                         from plan_batches pb
                                  join business_operations bo
                                            on pb.business_operation_id = bo.id
                                  left join shipment_conditions sc
                                            on pb.shipment_condition_id = sc.id
                                  left join sales_places sp
                                            on pb.sales_place_id = sp.id
                                  left join enlarged_directions ed
                                            on sp.enlarged_direction_id = ed.id
                                  left join oil_types ot
                                            on ot.id = pb.oil_type_id
                                  left join counterparties c
                                            on pb.customer_id = c.id
                                  left join supply_conditions
                                            on pb.supply_condition_id = supply_conditions.id
                                  left join lateral (select sum(tapa.value) as value,
                                                            date_trunc('month', ta.date)::date as act_date
                                                     from transshipment_act_positions tap
                                                              join transshipment_acts ta
                                                                   on tap.act_id = ta.id
                                                              join transshipment_act_types tat
                                                                   on ta.transshipment_act_type_id = tat.id
                                                              left join transshipment_act_position_amounts tapa
                                                                        on tapa.position_id = tap.id
                                                                            and tapa.uom_id = (select u.id
                                                                                               from uoms u
                                                                                               where u.code = '267')
                                                     where pb.id = tap.plan_batch_id
                                                       and not tap.deleted
                                                       and ta.cargo_type = 'OIL'
                                                       and not (exists (
                                                         select 1
                                                         from transshipment_act_positions
                                                                  join transshipment_acts as acts
                                                                       on transshipment_act_positions.act_id = acts.id
                                                                  join transshipment_act_types
                                                                       on acts.transshipment_act_type_id = transshipment_act_types.id
                                                         where (
                                                                           ta.id = transshipment_act_positions.previous_act_id
                                                                       and not transshipment_act_types.outside
                                                                       and not transshipment_act_positions.deleted
                                                                   )
                                                     ))
                                                       and tat.action_type <> 'COMMISSION_ACCEPTANCE'
                                                       and not tat.outside
                                                     group by act_date) position_info on true
                         where not pb.deleted
                           and (
                                sc.code = '6'
                                    and bo.plan_batch_type = 'COMMISSION_OIL_WITH_TRANSPORTATION'
                                or sc.code = '11'
                                    and bo.plan_batch_type = 'COMMISSION_OIL_WITHOUT_TRANSPORTATION'
                                    and supply_conditions.code is distinct from '13'
                             )
                         group by c.id, sp.id, ACT_DATE, ed.id, ot.id)

select ti.NOM_LAYCANMIN,
       ti.PERIOD,
       ti.PORT_NAME,
       ti.PORT_GR_ID,
       ti.POSITION,
       ti.DATES_BATH,
       ti.DATE_OTGR,
       ti.VESSEL_NAME,
       ti.OIL_TYPE_NAME,
       ti.BUYER_NAME,
       ti.BUYER_ID,
       (ti.QUANTITY_BBL / ti.NET_WEIGHT)::numeric(19, 4) as CF,
       ti.NET_WEIGHT,
       ti.QUANTITY_BBL
from tankerload_info ti
union all
select pbi.ACT_DATE as NOM_LAYCANMIN,
       pbi.ACT_DATE as PERIOD,
       pbi.PORT_NAME,
       pbi.PORT_GR_ID,
       null,
       null,
       null,
       null,
       pbi.OIL_TYPE_NAME,
       pbi.BUYER_NAME,
       pbi.BUYER_ID,
       (pbi.QUANTITY_BBL / pbi.NET_WEIGHT)::numeric(19, 4) as CF,
       pbi.NET_WEIGHT,
       pbi.QUANTITY_BBL
from plan_batch_info pbi;

comment on view v_data_for_budget_rep is 'Для отчета Бюджет, стандартный вариант';
comment on column v_data_for_budget_rep.NOM_LAYCANMIN is 'Дата постановки танкера';
comment on column v_data_for_budget_rep.PERIOD is 'Месяц поставки';
comment on column v_data_for_budget_rep.PORT_NAME is 'Направление поставки (Название)';
comment on column v_data_for_budget_rep.PORT_GR_ID is 'Уникальный идентификатор укрупненного направления поставки';
comment on column v_data_for_budget_rep.POSITION is 'Позиция (очередность погрузки)';
comment on column v_data_for_budget_rep.DATES_BATH is 'Даты позиции из номинации';
comment on column v_data_for_budget_rep.DATE_OTGR is 'Дата отгрузки';
comment on column v_data_for_budget_rep.VESSEL_NAME is 'Наименование транспортного средства';
comment on column v_data_for_budget_rep.OIL_TYPE_NAME is 'Груз (Название)';
comment on column v_data_for_budget_rep.BUYER_NAME is 'Покупатель (Название)';
comment on column v_data_for_budget_rep.BUYER_ID is 'Покупатель (КССС-код)';
comment on column v_data_for_budget_rep.CF is 'Коэффициент пересчета тонн в баррели';
comment on column v_data_for_budget_rep.NET_WEIGHT is 'Масса нетто, т';
comment on column v_data_for_budget_rep.QUANTITY_BBL is 'Объем баррели';

grant select on v_data_for_budget_rep to alpha;
