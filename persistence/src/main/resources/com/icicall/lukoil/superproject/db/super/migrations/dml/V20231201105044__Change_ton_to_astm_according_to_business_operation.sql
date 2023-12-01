update transshipment_act_positions pa
set uom_id = ut.ton_uom_id
    from (select  ut.id as ton_uom_id
        from  uoms ut
        where ut.code = '2553') as ut
where pa.id in (
    select pa.id
    from transshipment_act_positions pa
        join plan_batches pb on pa.plan_batch_id = pb.id
        join business_operations bo on pb.business_operation_id = bo.id
        join transshipment_acts ta on pa.act_id = ta.id
        join transshipment_act_types tt on ta.transshipment_act_type_id = tt.id
        join shipment_conditions sc on ta.shipment_condition_id = sc.id
    where bo.code in ('102020', '102030')
        and tt.action_type = 'RECEIPT'
        and ta.cargo_type = 'OIL'
        and sc.code = '6'
    );

update transshipment_act_positions pa
set uom_id = ut.ton_uom_id
    from (select  ut.id as ton_uom_id
        from  uoms ut
        where ut.code = '2553') as ut
where pa.id in (
    select pa.id
    from transshipment_act_positions pa
        join plan_batches pb on pa.plan_batch_id = pb.id
        join business_operations bo on pb.business_operation_id = bo.id
        join transshipment_acts ta on pa.act_id = ta.id
        join transshipment_act_types tt on ta.transshipment_act_type_id = tt.id
    where bo.code = '102050'
        and tt.action_type = 'COMMISSION_ACCEPTANCE'
        and ta.cargo_type = 'OIL'
    );

update transshipment_acts ta
set uom_id = ut.ton_uom_id
    from (select  ut.id as ton_uom_id
        from  uoms ut
        where ut.code = '2553') as ut
where ta.id in (
    select ta.id
    from transshipment_acts ta
        join transshipment_act_positions pa on pa.act_id = ta.id
        join plan_batches pb on pa.plan_batch_id = pb.id
        join business_operations bo on pb.business_operation_id = bo.id
        join transshipment_act_types tt on ta.transshipment_act_type_id = tt.id
    where bo.code in ('102020', '102030')
        and tt.action_type = 'RECEIPT'
        and ta.cargo_type = 'OIL'
    );

update transshipment_acts ta
set uom_id = ut.ton_uom_id
    from (select  ut.id as ton_uom_id
        from  uoms ut
        where ut.code = '2553') as ut
where ta.id in (
    select ta.id
    from transshipment_acts ta
        join transshipment_act_positions pa on pa.act_id = ta.id
        join plan_batches pb on pa.plan_batch_id = pb.id
        join business_operations bo on pb.business_operation_id = bo.id
        join transshipment_act_types tt on ta.transshipment_act_type_id = tt.id
    where bo.code = '102050'
        and tt.action_type = 'COMMISSION_ACCEPTANCE'
        and ta.cargo_type = 'OIL'
    );
