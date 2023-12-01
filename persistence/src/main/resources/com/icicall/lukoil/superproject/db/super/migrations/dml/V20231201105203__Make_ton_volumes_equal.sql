update transshipment_act_position_amounts as a
set value = pos.value
    from (select p.id, p.value, p.uom_id
      from transshipment_act_positions p
               join transshipment_act_position_amounts a on a.position_id = p.id
               join transshipment_acts ta on ta.id = p.act_id
               join uoms u on p.uom_id = u.id
      where ta.cargo_type = 'OIL'
        and u.code = '122') pos
where a.position_id = pos.id and a.uom_id = pos.uom_id;

update transshipment_act_amounts as a
set value = ta.value
    from (select p.id, p.value, p.uom_id
      from transshipment_acts p
               join transshipment_act_amounts a on a.transshipment_act_id = p.id
               join uoms u on p.uom_id = u.id
      where p.cargo_type = 'OIL'
        and u.code = '122') ta
where a.transshipment_act_id = ta.id and a.uom_id = ta.uom_id;
