create or replace view v_pi_destinat as
select distinct
    up.id                               as ID,
    up.destination                      as NAME_EN,
    rn.code                             as PORT_CODE,
    coalesce(rn.english_name, rn.name)  as REP_NAME
from unload_points up
         join loading_instruction_unload_points liup on up.id = liup.unload_point_id
         join loading_instructions li on liup.loading_instruction_id = li.id
         join tankerloads t on li.tankerload_id = t.id
         join route_nodes rn on t.departure_point_id = rn.id;

comment on view v_pi_destinat is 'Просмотр уникальных поставок с каждого порта';
comment on column v_pi_destinat.ID is 'ID пункта разгрузки';
comment on column v_pi_destinat.NAME_EN is 'Наименование пункта разгрузки';
comment on column v_pi_destinat.PORT_CODE is 'КССС-код порта танкерной номинации';
comment on column v_pi_destinat.REP_NAME is 'Наименование порта танкерной номинации';

grant select on v_pi_destinat TO alpha;
