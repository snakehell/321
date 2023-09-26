-- FILL FOR AUTO
update route_nodes rn
set transportation_type = 'AUTO'
where rn.knote ~ '^A\d+';

-- FILL FOR RAILWAY
update route_nodes rn
set transportation_type = 'RAILWAY'
where rn.knote ~ '^(J\d+)|(JN\d+)';

-- FILL FOR PIPE (OIL)
update route_nodes rn
set transportation_type = 'PIPE',
    cargo_type         = 'OIL'
where rn.knote ~ '^T\d+';

-- FILL FOR PIPE (OIL_PRODUCT)
update route_nodes rn
set transportation_type = 'PIPE',
    cargo_type         = 'OIL_PRODUCT'
where rn.knote ~ '^TNP(?!0000000)\d+';

-- FILL FOR PIPE (GAS_CONDENSATE)
update route_nodes rn
set transportation_type = 'PIPE',
    cargo_type         = 'GAS_CONDENSATE'
where rn.knote ~ '^G\d+';

-- FILL FOR PIPE (SEA + RIVER)
update route_nodes rn
set transportation_type = 'WATER'
where rn.knote ~ '^V\d+';

-- FILL FOR PIPE (TANK)
update route_nodes rn
set transportation_type = 'TANK'
where rn.knote ~ '^X\d+';
