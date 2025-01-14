drop view if exists v_ships_licence_zone;

--В поле licence_area_reg_num реализован вывод серии и типа лицензии как в интерфейсе.
create or replace view v_ships_licence_zone as
with types (english_type, russian_type) as (
    values  ('VE', 'ВЭ'),
            ('ZE', 'ЗЭ'),
            ('ME', 'МЭ'),
            ('NP', 'НП'),
            ('NR', 'НР'),
            ('NE', 'НЭ'),
            ('PR', 'ПР'),
            ('PE', 'ПЭ'),
            ('TR', 'ТР'),
            ('BRDZH', 'БРДЗХ'),
            ('OE', 'ОЭ'),
            ('PG', 'ПГ'))
select pb.shipping_period      as SHIP_PERIOD,
       pb.id                   as CON_NUMBER,
       sp.name                 as SD_NAME,
       shipped_amounts.ton_gross    as GROSS,
       shipped_amounts.ton_netto    as NET,
       shipped_amounts.ton_astm     as ASTM,
       licences.names          as LICENCE_AREA_REG_NUM
from plan_batches pb
         join sales_places sp
             on sp.id = pb.sales_place_id
         cross join lateral (
            select string_agg(concat(sl.series || sl.number || types.russian_type), ', ')::varchar names
            from subsoil_licences sl
                     join plan_batch_subsoil_tract_volumes pbstv
                         on pb.id = pbstv.plan_batch_id
                     join types
                         on types.english_type = sl.type
            where sl.tract_id = pbstv.subsoil_tract_id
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
