drop view if exists v_li_head_data;

--В связи с добавлением признака удаления для позиций танкерной номинации из выборки были исключены удаленные позиции.
create or replace view v_li_head_data as
select tap.id                   as SH_ID,
       tap.act_id               as DAA_ID,
       li.charter_party_date    as CP_DATE
from transshipment_act_positions tap
         join tankerload_positions tp
              on tap.tankerload_position_id = tp.id
         join loading_instructions li
              on tp.loading_instruction_id = li.id
where not tap.deleted
  and not tp.deleted;

comment on view v_li_head_data is 'Дата чартера';
comment on column v_li_head_data.SH_ID is 'ID позиции акта';
comment on column v_li_head_data.DAA_ID is 'ID акта';
comment on column v_li_head_data.CP_DATE is 'Дата чартера';

grant select on v_li_head_data to alpha;
