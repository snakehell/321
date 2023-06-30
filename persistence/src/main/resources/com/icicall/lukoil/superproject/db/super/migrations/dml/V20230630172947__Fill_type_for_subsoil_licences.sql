update subsoil_licences set type = case
    when type_code = 2263124 then 'VE'
    when type_code = 2263130 then 'ZE'
    when type_code = 2263136 then 'ME'
    when type_code = 2263138 then 'NP'
    when type_code = 2263140 then 'NR'
    when type_code = 2263142 then 'NE'
    when type_code = 2263146 then 'PR'
    when type_code = 2263148 then 'PE'
    when type_code = 2263150 then 'TR'
    when type_code = 2429406 then 'BRDZH'
    when type_code = 3155637 then 'OE'
    when type_code = 3251611 then 'PG'
end
;
