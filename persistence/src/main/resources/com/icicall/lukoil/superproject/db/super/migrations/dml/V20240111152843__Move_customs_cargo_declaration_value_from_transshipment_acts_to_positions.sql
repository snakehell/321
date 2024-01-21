update transshipment_act_positions as tap
    set customs_cargo_declaration = ta.customs_cargo_declaration
from transshipment_acts as ta
where tap.act_id = ta.id and ta.customs_cargo_declaration is not null
