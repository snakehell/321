update business_operations set market = case
    when code = '201010' then 'INTERNAL'
    when code = '201020' then 'INTERNAL'
    when code = '201030' then 'INTERNAL'
    when code = '301010' then 'INTERNAL'
    when code = '302010' then 'EXPORT'
    when code = '302020' then 'EXPORT'
    when code = '302030' then 'EXPORT'
    when code = '102040' then 'EXPORT'
    when code = '102050' then 'EXPORT'
    when code = '102010' then 'EXPORT'
    when code = '102020' then 'EXPORT'
    when code = '102030' then 'EXPORT'
end;
