update cargo_flows cf
set active = exists(select 1 from cargo_flows_business_operations cfbo where cf.id = cfbo.cargo_flow_id);
