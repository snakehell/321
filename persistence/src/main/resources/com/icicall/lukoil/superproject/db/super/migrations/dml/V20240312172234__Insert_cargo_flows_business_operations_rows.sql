-- BUSINESS OPERATION 102010
insert into cargo_flows_business_operations(cargo_flow_id, business_operation_id)
select vals.cargo_flow_id, vals.business_operation_id
from (select cf.id                                                            as cargo_flow_id,
             (select id from business_operations bo where bo.code = '102010') as business_operation_id
      from cargo_flows cf
               join sales_places sp on sp.id = cf.sales_places_id
      where sp.code in ('34', '131')) as vals
where not exists(select 1
                 from cargo_flows_business_operations cfbo
                 where cfbo.cargo_flow_id = vals.cargo_flow_id
                   and cfbo.business_operation_id = vals.business_operation_id);

-- BUSINESS OPERATION 102020
insert into cargo_flows_business_operations(cargo_flow_id, business_operation_id)
select vals.cargo_flow_id, vals.business_operation_id
from (select cf.id                                                            as cargo_flow_id,
             (select id from business_operations bo where bo.code = '102020') as business_operation_id
      from cargo_flows cf
               join sales_places sp on sp.id = cf.sales_places_id
      where cf.cargo_type = 'OIL'
        and sp.code in ('66', '70', '1717')) as vals
where not exists(select 1
                 from cargo_flows_business_operations cfbo
                 where cfbo.cargo_flow_id = vals.cargo_flow_id
                   and cfbo.business_operation_id = vals.business_operation_id);

-- BUSINESS OPERATION 102040
insert into cargo_flows_business_operations(cargo_flow_id, business_operation_id)
select vals.cargo_flow_id, vals.business_operation_id
from (select cf.id                                                            as cargo_flow_id,
             (select id from business_operations bo where bo.code = '102040') as business_operation_id
      from cargo_flows cf
               join sales_places sp on sp.id = cf.sales_places_id
      where sp.code in ('1804', '2063')) as vals
where not exists(select 1
                 from cargo_flows_business_operations cfbo
                 where cfbo.cargo_flow_id = vals.cargo_flow_id
                   and cfbo.business_operation_id = vals.business_operation_id);

-- BUSINESS OPERATION 102050
insert into cargo_flows_business_operations(cargo_flow_id, business_operation_id)
select vals.cargo_flow_id, vals.business_operation_id
from (select cf.id                                                            as cargo_flow_id,
             (select id from business_operations bo where bo.code = '102050') as business_operation_id
      from cargo_flows cf
               join sales_places sp on sp.id = cf.sales_places_id
      where sp.code in ('79', '122', '1817')) as vals
where not exists(select 1
                 from cargo_flows_business_operations cfbo
                 where cfbo.cargo_flow_id = vals.cargo_flow_id
                   and cfbo.business_operation_id = vals.business_operation_id);

-- BUSINESS OPERATION 201010
insert into cargo_flows_business_operations(cargo_flow_id, business_operation_id)
select vals.cargo_flow_id, vals.business_operation_id
from (select cf.id                                                            as cargo_flow_id,
             (select id from business_operations bo where bo.code = '201010') as business_operation_id
      from cargo_flows cf
      where cf.cargo_type = 'OIL'
        and cf.market = 'INTERNAL'
        and cf.departure_point_id = cf.destination_point_id) as vals
where not exists(select 1
                 from cargo_flows_business_operations cfbo
                 where cfbo.cargo_flow_id = vals.cargo_flow_id
                   and cfbo.business_operation_id = vals.business_operation_id);

-- BUSINESS OPERATION 201020
insert into cargo_flows_business_operations(cargo_flow_id, business_operation_id)
select vals.cargo_flow_id, vals.business_operation_id
from (select cf.id                                                            as cargo_flow_id,
             (select id from business_operations bo where bo.code = '201020') as business_operation_id
      from cargo_flows cf
      where cf.cargo_type = 'GAS_CONDENSATE'
        and cf.departure_point_id = cf.destination_point_id) as vals
where not exists(select 1
                 from cargo_flows_business_operations cfbo
                 where cfbo.cargo_flow_id = vals.cargo_flow_id
                   and cfbo.business_operation_id = vals.business_operation_id);

-- BUSINESS OPERATION 301010
insert into cargo_flows_business_operations(cargo_flow_id, business_operation_id)
select vals.cargo_flow_id, vals.business_operation_id
from (select cf.id                                                            as cargo_flow_id,
             (select id from business_operations bo where bo.code = '301010') as business_operation_id
      from cargo_flows cf
      where cf.cargo_type = 'OIL'
        and cf.market = 'INTERNAL'
        and cf.departure_point_id != cf.destination_point_id) as vals
where not exists(select 1
                 from cargo_flows_business_operations cfbo
                 where cfbo.cargo_flow_id = vals.cargo_flow_id
                   and cfbo.business_operation_id = vals.business_operation_id);

-- BUSINESS OPERATION 501010
insert into cargo_flows_business_operations(cargo_flow_id, business_operation_id)
select vals.cargo_flow_id, vals.business_operation_id
from (select cf.id                                                            as cargo_flow_id,
             (select id from business_operations bo where bo.code = '501010') as business_operation_id
      from cargo_flows cf
      where cf.cargo_type = 'OIL_PRODUCT') as vals
where not exists(select 1
                 from cargo_flows_business_operations cfbo
                 where cfbo.cargo_flow_id = vals.cargo_flow_id
                   and cfbo.business_operation_id = vals.business_operation_id);
