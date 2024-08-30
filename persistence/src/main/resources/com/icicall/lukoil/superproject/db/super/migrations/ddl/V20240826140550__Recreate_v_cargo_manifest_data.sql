drop view if exists v_cargo_manifest_data;

--Cкорректировано заполнение поля CARGO_MANIFEST_GROSS, также отображаются только те акты, которые выводятся в представлении v_daas_qtty, и позиции которых связаны с позициями танкерных номинаций.
create or replace view v_cargo_manifest_data as
select distinct ta.id               as DAAS_ID,
                gross.value         as CARGO_MANIFEST_GROSS,
                water.value         as WATER,
                sediments.value     as IMPURITIES
FROM transshipment_act_positions tap
         join transshipment_acts ta
              on tap.act_id = ta.id
         join transshipment_act_amounts gross
              on (gross.transshipment_act_id = ta.id
                  and gross.uom_id = (select id
                                      from uoms
                                      where uoms.code = '388'))
         left join transshipment_act_volume_weight_recalc_params water
                   on ta.id = water.act_id and water.code = 'MASS_FRACTION_WATER'
         left join transshipment_act_volume_weight_recalc_params sediments
                   on ta.id = sediments.act_id and sediments.code = 'MASS_FRACTION_SEDIMENTS'
where ta.cargo_type = 'OIL'
    and tap.tankerload_position_id is not null
    and not tap.deleted;

comment on view v_cargo_manifest_data is 'Для данных из номинации о характеристиках акта';
comment on column v_cargo_manifest_data.DAAS_ID is 'ID акта';
comment on column v_cargo_manifest_data.CARGO_MANIFEST_GROSS is 'Масса брутто к отгрузке, т';
comment on column v_cargo_manifest_data.WATER is 'Содержание воды (массовая доля), %';
comment on column v_cargo_manifest_data.IMPURITIES is 'Содержание механических примесей (массовая доля), %';

grant select on v_cargo_manifest_data to alpha;
