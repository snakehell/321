update shipments as s
set weight_with_impurities = s.weight;

update shipments_aud as sa
set weight_with_impurities = sa.weight;
