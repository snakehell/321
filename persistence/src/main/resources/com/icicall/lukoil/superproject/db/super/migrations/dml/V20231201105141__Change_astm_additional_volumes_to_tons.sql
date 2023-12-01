update transshipment_act_amounts as pa
set uom_id = changes.ton_uom_id
    from (select  ut.id as ton_uom_id, ua.id as astm_uom_id
        from  uoms ut, uoms ua
        where ut.code = '122' and ua.code = '2553') as changes
where pa.uom_id = changes.astm_uom_id;

update transshipment_act_position_amounts as pa
set uom_id = changes.ton_uom_id
    from (select  ut.id as ton_uom_id, ua.id as astm_uom_id
        from  uoms ut, uoms ua
        where ut.code = '122' and ua.code = '2553') as changes
where pa.uom_id = changes.astm_uom_id;
