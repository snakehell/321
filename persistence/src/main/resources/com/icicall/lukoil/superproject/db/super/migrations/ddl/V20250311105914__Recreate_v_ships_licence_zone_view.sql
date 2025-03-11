drop view if exists v_ships_licence_zone;

-- Выводилось несколько записей для 1 лицензии в LICENCE_AREA_REG_NUM, теперь выводятся только активные.
create or replace view v_ships_licence_zone as
select pb.shipping_period           as SHIP_PERIOD,
       pb.id                        as CON_NUMBER,
       sp.name                      as SD_NAME,
       shipped_amounts.ton_gross    as GROSS,
       shipped_amounts.ton_netto    as NET,
       shipped_amounts.ton_astm     as ASTM,
       licences.names               as LICENCE_AREA_REG_NUM
from plan_batches pb
    join sales_places sp
        on sp.id = pb.sales_place_id
    cross join lateral (
        select string_agg(concat(sl.series || sl.number || sl.kind), ', ')::varchar names
        from (select sl.series,
                     sl.number,
                     sl.kind,
                     sl.tract_id,
                     row_number() over (
                         partition by sl.tract_id
                         order by
                             case
                                 when sl.status = 'ACTIVE' then 1
                                 else 0
                                 end desc,
                             sl.end_date desc
                         ) as rn
              from subsoil_licences sl
             ) sl
        join plan_batch_subsoil_tract_volumes pbstv
            on pb.id = pbstv.plan_batch_id
        where sl.tract_id = pbstv.subsoil_tract_id
            and sl.rn = 1
        group by pb.id
    ) licences
    cross join lateral (
        select sum(pos.value) as ton_netto,
               sum(position_amounts.ton_gross) as ton_gross,
               sum(position_amounts.ton_astm) as ton_astm
        from transshipment_act_positions pos
        join transshipment_acts ta
            on pos.act_id = ta.id
        left join(
            select pa.position_id,
                   max(case when u.code = '388' then value end) as ton_gross,
                   max(case when u.code = '2553' then value end) as ton_astm
            from transshipment_act_position_amounts pa
            join uoms u on pa.uom_id = u.id
            group by pa.position_id
        ) position_amounts on pos.id = position_amounts.position_id
        where pos.plan_batch_id = pb.id
          and not pos.deleted
          and ta.operation = 'RECEIPT'
    ) shipped_amounts
where pb.cargo_type in ('OIL', 'GAS_CONDENSATE')
  and pb.readiness_status = 'COMPLETE'
  and not pb.deleted;

comment on view v_ships_licence_zone is 'Для отчета по лицензионным участкам';
comment on column v_ships_licence_zone.SHIP_PERIOD is 'Месяц поставки';
comment on column v_ships_licence_zone.CON_NUMBER is 'Номер партии';
comment on column v_ships_licence_zone.SD_NAME is 'Направление поставки (название)';
comment on column v_ships_licence_zone.GROSS IS 'Масса брутто, т';
comment on column v_ships_licence_zone.NET IS 'Масса нетто, т';
comment on column v_ships_licence_zone.ASTM IS 'Масса ASTM, т';
comment on column v_ships_licence_zone.LICENCE_AREA_REG_NUM is 'Лицензионный участок';

grant select on v_ships_licence_zone to alpha, powerbi;
