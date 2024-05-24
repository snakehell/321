create or replace view v_grand_district as
select ed.external_code                     as ID,
       ed.name                              as DNAME
from enlarged_directions ed;

comment on view v_grand_district is 'Укрупненные направления';
comment on column v_grand_district.ID is 'Внешний код';
comment on column v_grand_district.DNAME is 'Название';

grant select on v_grand_district to alpha;
