update shipments as s
set weight = s.net_weight
where s.net_weight is not null;

update shipments_aud as sa
set weight = sa.net_weight
where sa.net_weight is not null;
