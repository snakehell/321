update transshipment_acts as a
    set creator = case
        when f.cargo_type = 'OIL_PRODUCT'
                 and f.action_type = 'RECEIPT'
                 and f.shipment_condition_code = '6'
                 and f.username is null
            then 'CONVERTER'
        else 'USER' end
from (select a.id act_id, a.cargo_type, t.action_type, sc.code shipment_condition_code, c.username
      from transshipment_acts a
          join transshipment_act_types t on t.id = a.transshipment_act_type_id
          join shipment_conditions sc on sc.id = a.shipment_condition_id
          left join transshipment_acts_aud h on h.id = a.id and h.revtype = 0
          left join custom_revinfo c on c.id = h.rev) f
where f.act_id = a.id;
