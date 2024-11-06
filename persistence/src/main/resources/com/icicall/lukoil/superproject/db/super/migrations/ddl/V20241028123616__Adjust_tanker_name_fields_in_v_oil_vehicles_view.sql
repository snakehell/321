drop view if exists v_oil_vehicles;

--Скорректированы поля VNAME и VNAME_EN (отображались устаревшие наименование, теперь актуальные).
create or replace view v_oil_vehicles as
select tankers.id               as OILVEHICLES_ID,
       tn.name                  as VNAME,
       tn.english_name          as VNAME_EN,
       tankers.imo              as IMO,
       tankers.mmsi             as MMSI
from tankers
join tanker_names tn
    on tn.tanker_id = tankers.id
    and tn.till_date is null;

comment on view v_oil_vehicles is 'Транспортные средства из ИСУ ЛУКОЙЛ';
comment on column v_oil_vehicles.OILVEHICLES_ID is 'ID транспортного средства';
comment on column v_oil_vehicles.VNAME is 'Наименование транспортного средства';
comment on column v_oil_vehicles.VNAME_EN is 'Наименование транспортного средства на английском языке';
comment on column v_oil_vehicles.IMO is 'Идентификатор ИМО';
comment on column v_oil_vehicles.MMSI is 'MMSI';

grant select on v_oil_vehicles to alpha;
