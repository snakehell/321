create or replace view v_cargo_manifest_data as
select acts.id                                  as DAAS_ID,
       mass.planned_gross_loading_volume        as CARGO_MANIFEST_GROSS,
       water.value                              as WATER,
       sediments.value                          as IMPURITIES
from transshipment_acts acts
    left join transshipment_act_volume_weight_recalc_params water
        on acts.id = water.act_id and water.code = 'MASS_FRACTION_WATER'
    left join transshipment_act_volume_weight_recalc_params sediments
        on acts.id = sediments.act_id and sediments.code = 'MASS_FRACTION_SEDIMENTS'
    left join lateral (select distinct tl.planned_gross_loading_volume
                       from tankerloads tl
                            join tankerload_positions tlp on tl.id = tlp.tankerload_id
                            join transshipment_act_positions positions on tlp.id = positions.tankerload_position_id
                            where acts.id = positions.act_id and not positions.deleted) mass on true
where acts.cargo_type = 'OIL';

comment on view v_cargo_manifest_data is 'Для данных из номинации о характеристиках акта';
comment on column v_cargo_manifest_data.DAAS_ID is 'ID акта';
comment on column v_cargo_manifest_data.CARGO_MANIFEST_GROSS is 'Масса брутто к отгрузке, т';
comment on column v_cargo_manifest_data.WATER is 'Содержание воды (массовая доля), %';
comment on column v_cargo_manifest_data.IMPURITIES is 'Содержание механических примесей (массовая доля), %';

grant select on v_cargo_manifest_data to alpha;
