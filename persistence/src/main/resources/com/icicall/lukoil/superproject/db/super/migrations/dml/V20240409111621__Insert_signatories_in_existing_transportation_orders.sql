update transportation_orders t
set tr_order_signatory_name = 'Артём',
    tr_order_signatory_middle_name = 'Иванович',
    tr_order_signatory_last_name = 'Мясоедов'
where t.id in (
    select tr.id
    from transportation_orders tr
        join plan_batches pb on tr.plan_batch_id = pb.id
    where pb.cargo_type = 'OIL_PRODUCT'
      and tr.transportation_order_type = 'SINGLE'
);

update transportation_orders t
set tr_order_signatory_name = 'Андрей',
    tr_order_signatory_middle_name = 'Юрьевич',
    tr_order_signatory_last_name = 'Чернышев'
where t.id in (
    select tr.id
    from transportation_orders tr
        join plan_batches pb on tr.plan_batch_id = pb.id
    where pb.cargo_type = 'OIL'
      and tr.transportation_order_type = 'SINGLE'
);
