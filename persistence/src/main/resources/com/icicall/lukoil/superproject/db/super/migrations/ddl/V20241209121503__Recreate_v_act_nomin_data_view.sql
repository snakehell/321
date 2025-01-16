drop view if exists v_act_nomin_data;

--В связи с добавлением признака удаления для позиций танкерной номинации из выборки были исключены удаленные позиции.
create or replace view v_act_nomin_data as
select tap.id                                    as shipmentcard_id,
       tap.act_id                                as shipment_docid,
       tank.shipping_date_since                  as shipping_date_since,
       tank.shipping_date_till                   as shipping_date_till,
       tank.berth                                as berth,
       tank.loading_order_position               as loading_order_position
from transshipment_act_positions tap
         join tankerload_positions tankp
              on tap.tankerload_position_id = tankp.id
         join tankerloads tank
              on tankp.tankerload_id = tank.id
where not tap.deleted
  and tank.cargo_type = 'OIL'
  and not tankp.deleted;

comment on view v_act_nomin_data is 'Для отображения данных о связанной танкерной номинации';
comment on column v_act_nomin_data.shipmentcard_id is 'ID позиции акта';
comment on column v_act_nomin_data.shipment_docid is 'ID акта';
comment on column v_act_nomin_data.shipping_date_since is 'Танкерные номинации. Дата погрузки, с';
comment on column v_act_nomin_data.shipping_date_till is 'Танкерные номинации. Дата погрузки, по';
comment on column v_act_nomin_data.berth is 'Танкерные номинации. Номер причала';
comment on column v_act_nomin_data.loading_order_position is 'Танкерные номинации. Позиция (очередность погрузки)';

grant select on v_act_nomin_data to alpha;
