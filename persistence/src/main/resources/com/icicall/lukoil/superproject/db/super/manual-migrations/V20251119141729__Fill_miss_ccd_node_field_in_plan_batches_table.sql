update plan_batches pb
set miss_ccd_note = updatable_pb.miss_ccd_note
from (select pb.id,
             (case
                  when sc.code = '11' then 'Центральная энергетическая таможня'
                  else 'Будет предоставлена дополнительно' end) as miss_ccd_note
      from plan_batches pb
               join business_operations bo on bo.id = pb.business_operation_id
               join shipment_conditions sc on sc.id = pb.shipment_condition_id
      where readiness_status = 'COMPLETE'
        and pb.temporary_custom_declaration_id is null
        and bo.code in ('102010', '102020', '102030', '501010', '302040')
        and pb.id not in (select pb.id
                          from plan_batches pb
                                   join business_operations bo on bo.id = pb.business_operation_id
                                   join lateral (select id, ccd as ccd
                                                 from transportation_orders
                                                 where plan_batch_id = pb.id
                                                 order by serial_number desc, change_number desc
                                                 limit 1) last_order on true
                          where readiness_status = 'COMPLETE'
                            and pb.temporary_custom_declaration_id is null
                            and last_order.ccd is not null
                            and bo.code in ('102010', '102020', '102030', '501010', '302040'))) updatable_pb
where pb.id = updatable_pb.id;

update transportation_orders t_order
set ccd = miss_ccd_note
from (select last_order.id                                      as order_id,
             (case
                  when sc.code = '11' then 'Центральная энергетическая таможня'
                  else 'Будет предоставлена дополнительно' end) as miss_ccd_note
      from plan_batches pb
               join business_operations bo on bo.id = pb.business_operation_id
               join shipment_conditions sc on sc.id = pb.shipment_condition_id
               join lateral (select id, ccd
                             from transportation_orders
                             where plan_batch_id = pb.id
                             order by serial_number desc, change_number desc
                             limit 1) last_order on true
      where readiness_status = 'COMPLETE'
        and pb.temporary_custom_declaration_id is null
        and last_order.ccd is null
        and bo.code in ('102010', '102020', '102030', '501010', '302040')) updatable_order
where t_order.id = updatable_order.order_id;
