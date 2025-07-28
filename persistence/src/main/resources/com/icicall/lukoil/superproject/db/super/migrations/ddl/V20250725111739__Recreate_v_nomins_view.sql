-- Отображение наименования инспектора (SURVEYOR_NAME) на дату акта (SH_ID)
create or replace view v_nomins as
select t.id                                     as ID,
       t.shipping_date_since                    as NOM_LAYCANMIN,
       t.shipping_date_till                     as NOM_LAYCANMAX,
       t.berth                                  as NOM_PIER,
       tanker_name.name                         as TANKER_NAME_RUS,
       rn.name                                  as PORT_NAME,
       t.planned_gross_loading_volume           as PLANNED_GROSS_LOADING_VOLUME,
       t.loading_order_position                 as LOADING_ORDER_POSITION,
       t.plan_batch_since                       as PLAN_BATCH_SINCE,
       t.plan_batch_till                        as PLAN_BATCH_TILL,
       acts_info.loading_date                   as SHIP_DATE,
       up.destination                           as UNLOAD_POINT_NAME,
       t.cargo_type                             as CARGO_TYPE,
       rn.id                                    as DEPARTURE_POINT_ID,
       rn.code                                  as DEPARTURE_POINT_CODE,
       t.tanker_id                              as TANKER_ID,
       t.planned_gross_loading_volume_uom_id    as PLANNED_GROSS_LOADING_VOLUME_UOM_ID,
       t.planned_net_loading_volume             as PLANNED_NET_LOADING_VOLUME,
       t.planned_net_loading_volume_uom_id      as PLANNED_NET_LOADING_VOLUME_UOM_ID,
       t.tanker_flag                            as TANKER_FLAG,
       t.deleted                                as DELETED,
       t.transferring                           as TRANSFERRING,
       t.unload_point_id                        as UNLOAD_POINT_ID,
       t.readiness_status                       as READINESS_STATUS,
       t.surveyor_id                            as SURVEYOR_ID,
       surveyor.name                            as SURVEYOR_NAME,
       loading_instructions_info.cp_date        as CP_DATE
from tankerloads t
join route_nodes rn
    on rn.id = t.departure_point_id
left join unload_points up
    on t.unload_point_id = up.id
left join lateral get_counterparty_data(t.surveyor_id,
    case
        when t.transferring then ((t.plan_batch_till + interval '1 month')::date -1)
        else t.shipping_date_till
        end) surveyor on true
left join lateral (select tn.name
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
                        or tn.till_date is null)) tanker_name on true
left join lateral (select min(ta.date) as loading_date
                   from transshipment_acts ta
                   join transshipment_act_positions tap
                        on ta.id = tap.act_id
                   join transshipment_act_types tat
                        on ta.transshipment_act_type_id = tat.id
                   join shipment_conditions sc
                        on ta.shipment_condition_id = sc.id
                   join tankerload_positions tp
                        on tap.tankerload_position_id = tp.id
                   where (tp.tankerload_id = t.id
                        and not tap.deleted
                        and not tp.deleted
                        and tat.action_type = 'DISPATCH'
                        and sc.code = '11')) acts_info on true
left join lateral (select min(li.charter_party_date) as cp_date
                   from loading_instructions li
                   where li.tankerload_id = t.id) loading_instructions_info on true
where t.cargo_type = 'OIL';

comment on view v_nomins is 'Танкерные номинации';
comment on column v_nomins.ID is 'ID танкерной номинации';
comment on column v_nomins.NOM_LAYCANMIN is 'Дата погрузки, с';
comment on column v_nomins.NOM_LAYCANMAX is 'Дата погрузки, по';
comment on column v_nomins.NOM_PIER is 'Номер причала';
comment on column v_nomins.TANKER_NAME_RUS is 'Актуальное на дату номинации наименование танкера на русском языке';
comment on column v_nomins.PORT_NAME is 'Название порта';
comment on column v_nomins.PLANNED_GROSS_LOADING_VOLUME is 'Масса брутто к отгрузке';
comment on column v_nomins.LOADING_ORDER_POSITION is 'Позиция (очередность погрузки)';
comment on column v_nomins.PLAN_BATCH_SINCE is 'Период плановых партий с';
comment on column v_nomins.PLAN_BATCH_TILL is 'Период плановых партий по';
comment on column v_nomins.SHIP_DATE is 'Дата фактической погрузки';
comment on column v_nomins.UNLOAD_POINT_NAME is 'Название пункта разгрузки';
comment on column v_nomins.CARGO_TYPE is 'Тип груза';
comment on column v_nomins.DEPARTURE_POINT_ID is 'ID порта';
comment on column v_nomins.DEPARTURE_POINT_CODE is 'КССС-код порта';
comment on column v_nomins.TANKER_ID is 'ID танкера';
comment on column v_nomins.PLANNED_GROSS_LOADING_VOLUME_UOM_ID is 'ID единицы измерения брутто';
comment on column v_nomins.PLANNED_NET_LOADING_VOLUME is 'Масса нетто к отгрузке';
comment on column v_nomins.PLANNED_NET_LOADING_VOLUME_UOM_ID is 'ID единицы измерения нетто';
comment on column v_nomins.TANKER_FLAG is 'Флаг танкера';
comment on column v_nomins.DELETED is 'Признак удаления номинации';
comment on column v_nomins.TRANSFERRING is 'Признак переходящей номинации';
comment on column v_nomins.UNLOAD_POINT_ID is 'ID пункта разгрузки';
comment on column v_nomins.READINESS_STATUS is 'Статус готовности танкерной номинации';
comment on column v_nomins.SURVEYOR_ID is 'ID инспектора';
comment on column v_nomins.SURVEYOR_NAME is 'Название инспектора на русском языке';
comment on column v_nomins.CP_DATE is 'Дата чартера';

grant select on v_nomins to alpha, powerbi;
