create or replace view v_gr_district_ksss_district as
select ed.external_code                                 as GR_DISTRICT_ID,
       sp.code                                          as DISTRICT_CODE
from sales_places sp
    join enlarged_directions ed on sp.enlarged_direction_id = ed.id;

comment on view v_gr_district_ksss_district is 'Соответствие районов сбыта и укрупненных направлений';
comment on column v_gr_district_ksss_district.GR_DISTRICT_ID is 'Внешний код укрупненного направления';
comment on column v_gr_district_ksss_district.DISTRICT_CODE is 'Район сбыта (КССС-код)';

grant select on v_gr_district_ksss_district to alpha;
