create or replace view v_nom_prim as
select tc.id                      as ID_PRIM,
       tc.tankerload_id           as NOM_ID,
       tc.comment                 as TEXT_PRIM
from tankerload_comments tc;

comment on view v_nom_prim is 'Примечания к номинациям';
comment on column v_nom_prim.ID_PRIM is 'ID примечания';
comment on column v_nom_prim.NOM_ID is 'ID номинации';
comment on column v_nom_prim.TEXT_PRIM is 'Текст примечания';

grant select on v_nom_prim to alpha;
