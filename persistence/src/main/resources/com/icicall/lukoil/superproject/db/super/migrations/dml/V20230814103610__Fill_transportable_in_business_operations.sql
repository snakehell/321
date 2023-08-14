update business_operations set transportable = case
    when code = '201010' then false
    when code = '201020' then false
    when code = '201030' then false
    when code = '301010' then true
    when code = '302010' then true
    when code = '302020' then true
    when code = '302030' then true
    when code = '102040' then false
    when code = '102050' then false
    when code = '102010' then true
    when code = '102020' then true
    when code = '102030' then true
    when code = '501010' then true
end;