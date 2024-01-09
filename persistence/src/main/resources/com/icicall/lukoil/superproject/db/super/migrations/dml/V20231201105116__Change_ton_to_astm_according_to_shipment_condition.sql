update transshipment_act_positions pa
set uom_id = ut.ton_uom_id
    from (select  ut.id as ton_uom_id
        from  uoms ut
        where ut.code = '2553') as ut
where pa.act_id in (
    select ta.id
    from transshipment_acts ta
        join shipment_conditions sc on ta.shipment_condition_id = sc.id
    where sc.code = '11'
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
        join shipment_conditions sc on ta.shipment_condition_id = sc.id
    where sc.code = '11'
        and ta.cargo_type = 'OIL'
    );
