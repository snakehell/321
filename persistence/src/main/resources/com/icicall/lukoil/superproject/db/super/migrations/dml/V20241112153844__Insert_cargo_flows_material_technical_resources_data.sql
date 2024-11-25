with vals as (
    select cf.id as cargo_flow_id, p.id as product_id
    from cargo_flows cf
             join material_technical_resources p
                  on p.code = '2054'
    where cf.cargo_type = 'OIL'

    union all

    select cf.id, p.id
    from cargo_flows cf
             join material_technical_resources p
                  on p.code in ('12509', '18554')
    where cf.cargo_type = 'GAS_CONDENSATE'

    union all

    select cf.id, p.id
    from cargo_flows cf
             join counterparties cp on cp.id = cf.producer_id
             join route_nodes dep_p on cf.departure_point_id = dep_p.id
             join material_technical_resources p
                  on ((cp.code = '160982' and dep_p.code = '18928' and p.code = '1318')
                      or (cp.code = '160982' and dep_p.code <> '18928' and p.code in ('3251972', '3253418', '3253420'))
                      or (cp.code = '198349' and p.code = '3251972')
                      or (cp.code = '1078' and dep_p.code = '18928' and p.code = '1318')
                      or (cp.code = '1078' and dep_p.code <> '18928' and p.code = '3251972'))
    where cf.cargo_type = 'OIL_PRODUCT'
)
insert into cargo_flows_material_technical_resources (cargo_flow_id, material_id)
select cargo_flow_id, product_id
from vals
on conflict do nothing;
