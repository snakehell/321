-- Отображение наименований Покупателя (BUYER_NAME) и Контрагента из договора комиссии/закупки (OWNER) на дату отгрузки (DATE_OTGR)
create or replace view v_data_for_budget_rep1 as
with tankerload_info as
         (select t.id                                                                                                                                    as TANKERLOAD_ID,
                 pb.id                                                                                                                                   as PLAN_BATCH_ID,
                 t.shipping_date_since                                                                                                                   as NOM_LAYCANMIN,
                 date_trunc('month', coalesce(ta.date, t.plan_batch_till))::date                                                                         as PERIOD,
                 coalesce(rn.english_name, rn.name)                                                                                                      as PORT_NAME,
                 case when rn.code = '19951' then '3097717'
                      when rn.code = '12832' then '3097747'
                      else grouped_info.PORT_GR_ID end::varchar                                                                                          as PORT_GR_ID,
                 regexp_replace(t.loading_order_position, '[\D]', '', 'g')::varchar                                                                      as POSITION,
                 case when t.berth is null then concat(to_char(t.shipping_date_since,'DD') || '-' || to_char(t.shipping_date_till,'DD'))
                      else concat(to_char(t.shipping_date_since,'DD') || '-' || to_char(t.shipping_date_till,'DD') ||' (' ||t.berth||')') end::varchar   as DATES_BATH,
                 ta.date                                                                                                                                 as DATE_OTGR,
                 tanker_names.tanker_name_english                                                                                                        as VESSEL_NAME,
                 grouped_info.OIL_TYPE_NAME                                                                                                              as OIL_TYPE_NAME,
                 buyer.name                                                                                                                              as BUYER_NAME,
                 coalesce(owner_data.name, 'Не определен')                                                                                               as OWNER,
                 tap.value                                                                                                                               as NET,
                 pb.quantity_net                                                                                                                         as QUANTITY_NET,
                 t.planned_gross_loading_volume                                                                                                          as PLANNED_GROSS_LOADING_VOLUME,
                 position_bbl.value                                                                                                                      as BBL,
                 rn.code                                                                                                                                 as PORT_CODE,
                 --Эти поля добавлены по причине задвоения результатов (по позициям номинаций, и позициям актов).
                 --Ниже в подзапросе считается сумма по полю "Масса брутто к отгрузке" танкерной номинации, так как эта масса будет суммировать n раз, где n - кол-во позиций,
                 --масса перед подсчетом суммы разделится на n, и сумма будет считаться корректно, без задвоения результатов.
                 --Аналогично и второе поле для "Масса нетто, т" плановой партии, только здесь задвоение происходит по позициям актов внутри одной позиции номинации.
                 case when (count(tp.id) over (partition by t.id, grouped_info.OIL_TYPE_NAME, buyer.name, owner_data.name)) = 0 then 1
                      else count(tp.id) over (partition by t.id, grouped_info.OIL_TYPE_NAME, buyer.name, owner_data.name) end                                                                                     as FIRST_DENOMINATOR,
                 case when (count(tap.id) over (partition by tp.id, grouped_info.OIL_TYPE_NAME, buyer.name, owner_data.name)) = 0 then 1
                      else count(tap.id) over (partition by tp.id, grouped_info.OIL_TYPE_NAME, buyer.name, owner_data.name) end                                                                                   as SECOND_DENOMINATOR
          from tankerloads t
                   join route_nodes rn
                        on t.departure_point_id = rn.id
                   join (select tankerloads.id,
                                string_agg(distinct ed.external_code::varchar, ', ')::varchar as PORT_GR_ID,
                                case when count(distinct ot.name) > 1 then '*'
                                     else min(ot.name) end::varchar                           as OIL_TYPE_NAME
                         from tankerloads
                                  join route_nodes rn
                                       on tankerloads.departure_point_id = rn.id
                                  left join tankerload_positions tp
                                            on tankerloads.id = tp.tankerload_id
                                                and not tp.deleted
                                  left join plan_batches pb
                                            on tp.plan_batch_id = pb.id
                                  left join sales_places sp
                                            on pb.sales_place_id = sp.id
                                  left join enlarged_directions ed
                                            on sp.enlarged_direction_id = ed.id
                                  left join oil_types ot
                                            on ot.id = pb.oil_type_id
                         group by tankerloads.id) grouped_info on t.id = grouped_info.id
                   left join tankerload_positions tp
                             on t.id = tp.tankerload_id
                                 and not tp.deleted
                   left join transshipment_act_positions tap
                             on tap.tankerload_position_id = tp.id
                                 and not tap.deleted
                   left join transshipment_acts ta
                             on ta.id = tap.act_id
                   left join plan_batches pb
                             on tp.plan_batch_id = pb.id
                   left join contracts pc
                             on pb.purchase_contract_id = pc.id
                   left join counterparties owner
                             on pc.customer_id = owner.id
                                 or pb.id is null
                                    and owner.code = '979'
                                    and rn.code = '19951'
                   left join lateral get_counterparty_data(owner.id, ta.date) owner_data on true
                   left join lateral get_counterparty_data(pb.customer_id, ta.date) buyer on true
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
          where t.cargo_type = 'OIL' and not t.deleted),
     grouped_tankerload_info as
         (select distinct null::uuid,
                          null::integer,
                          NOM_LAYCANMIN,
                          PERIOD,
                          PORT_NAME,
                          PORT_GR_ID,
                          POSITION,
                          DATES_BATH,
                          DATE_OTGR,
                          VESSEL_NAME,
                          OIL_TYPE_NAME,
                          BUYER_NAME,
                          OWNER,
                          sum(NET) over (partition by PORT_NAME, PORT_GR_ID, POSITION, DATE_OTGR,
                              VESSEL_NAME, OIL_TYPE_NAME, BUYER_NAME, OWNER) as NET_WEIGHT,
                          sum(BBL) over (partition by PORT_NAME, PORT_GR_ID, POSITION, DATE_OTGR,
                              VESSEL_NAME, OIL_TYPE_NAME, BUYER_NAME, OWNER) as QUANTITY_BBL
          from tankerload_info
          where DATE_OTGR is not null
          union all
          select distinct null::uuid,
                          null::integer,
                          NOM_LAYCANMIN,
                          PERIOD,
                          PORT_NAME,
                          PORT_GR_ID,
                          POSITION,
                          DATES_BATH,
                          DATE_OTGR,
                          VESSEL_NAME,
                          OIL_TYPE_NAME,
                          BUYER_NAME,
                          OWNER,
                          coalesce(sum(QUANTITY_NET / SECOND_DENOMINATOR) over (partition by PERIOD, PORT_NAME, PORT_GR_ID, POSITION,
                              VESSEL_NAME, OIL_TYPE_NAME, BUYER_NAME, OWNER),
                                   sum(PLANNED_GROSS_LOADING_VOLUME / FIRST_DENOMINATOR) over (partition by PERIOD, PORT_NAME, PORT_GR_ID,
                                       POSITION, VESSEL_NAME, OIL_TYPE_NAME, BUYER_NAME, OWNER)) as NET_WEIGHT,
                          null::numeric as QUANTITY_BBL
          from tankerload_info
          where DATE_OTGR is null
            and PORT_CODE not in ('79', '19951')
          union all
          select distinct TANKERLOAD_ID,
                          PLAN_BATCH_ID,
                          NOM_LAYCANMIN,
                          PERIOD,
                          PORT_NAME,
                          PORT_GR_ID,
                          POSITION,
                          DATES_BATH,
                          DATE_OTGR,
                          VESSEL_NAME,
                          OIL_TYPE_NAME,
                          BUYER_NAME,
                          OWNER,
                          coalesce(QUANTITY_NET, PLANNED_GROSS_LOADING_VOLUME) as NET_WEIGHT,
                          null::numeric as QUANTITY_BBL
          from tankerload_info
          where DATE_OTGR is null
            and PORT_CODE in ('79', '19951')),
     plan_batch_info as (select position_info.act_date                  as ACT_DATE,
                                coalesce(sp.english_name, sp.name)      as PORT_NAME,
                                ed.external_code::varchar               as PORT_GR_ID,
                                ot.name                                 as OIL_TYPE_NAME,
                                owner.name                              as OWNER,
                                c.name                                  as BUYER_NAME,
                                sum(pb.quantity_net)                    as NET_WEIGHT,
                                7.21                                    as CF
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
                                  left join contracts pc
                                            on pb.purchase_contract_id = pc.id
                                  left join counterparties owner
                                            on pc.customer_id = owner.id
                                  left join supply_conditions
                                            on pb.supply_condition_id = supply_conditions.id
                                  left join lateral (select date_trunc('month', ta.date)::date as act_date
                                                     from transshipment_act_positions tap
                                                              join transshipment_acts ta
                                                                   on tap.act_id = ta.id
                                                              join transshipment_act_types tat
                                                                   on ta.transshipment_act_type_id = tat.id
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
                         group by c.id, sp.id, ACT_DATE, ed.id, ot.id, owner.name)

select 1 as SORT_ORDER,
       gti.NOM_LAYCANMIN,
       gti.PERIOD,
       gti.PORT_NAME,
       gti.PORT_GR_ID,
       gti.POSITION,
       gti.DATES_BATH,
       gti.DATE_OTGR,
       gti.VESSEL_NAME,
       gti.OIL_TYPE_NAME,
       gti.BUYER_NAME,
       gti.OWNER,
       (gti.QUANTITY_BBL / gti.NET_WEIGHT)::numeric(19, 4) as CF,
       gti.NET_WEIGHT::numeric(19, 3),
       gti.QUANTITY_BBL::numeric(19, 3)
from grouped_tankerload_info gti
union all
select 2 as SORT_ORDER,
       pbi.ACT_DATE as NOM_LAYCANMIN,
       pbi.ACT_DATE as PERIOD,
       pbi.PORT_NAME,
       pbi.PORT_GR_ID,
       null,
       null,
       null,
       null,
       pbi.OIL_TYPE_NAME,
       pbi.BUYER_NAME,
       pbi.OWNER,
       pbi.CF::numeric(19, 4),
       pbi.NET_WEIGHT::numeric(19, 3),
       (pbi.CF * pbi.NET_WEIGHT)::numeric(19, 3) as QUANTITY_BBL
from plan_batch_info pbi;

comment on view v_data_for_budget_rep1 is 'Для отчета Бюджет, вариант 1';
comment on column v_data_for_budget_rep1.SORT_ORDER is 'Номер для сортировки в MS Excel';
comment on column v_data_for_budget_rep1.NOM_LAYCANMIN is 'Дата постановки танкера';
comment on column v_data_for_budget_rep1.PERIOD is 'Месяц поставки';
comment on column v_data_for_budget_rep1.PORT_NAME is 'Направление поставки (Название)';
comment on column v_data_for_budget_rep1.PORT_GR_ID is 'Уникальный идентификатор укрупненного направления поставки';
comment on column v_data_for_budget_rep1.POSITION is 'Позиция (очередность погрузки)';
comment on column v_data_for_budget_rep1.DATES_BATH is 'Даты позиции из номинации';
comment on column v_data_for_budget_rep1.DATE_OTGR is 'Дата отгрузки';
comment on column v_data_for_budget_rep1.VESSEL_NAME is 'Наименование транспортного средства';
comment on column v_data_for_budget_rep1.OIL_TYPE_NAME is 'Груз (Название)';
comment on column v_data_for_budget_rep1.BUYER_NAME is 'Покупатель (Название)';
comment on column v_data_for_budget_rep1.OWNER is 'Контрагент из договора комиссии/закупки';
comment on column v_data_for_budget_rep1.CF is 'Коэффициент пересчета тонн в баррели';
comment on column v_data_for_budget_rep1.NET_WEIGHT is 'Масса нетто, т';
comment on column v_data_for_budget_rep1.QUANTITY_BBL is 'Объем баррели';

grant select on v_data_for_budget_rep1 to alpha, powerbi;
