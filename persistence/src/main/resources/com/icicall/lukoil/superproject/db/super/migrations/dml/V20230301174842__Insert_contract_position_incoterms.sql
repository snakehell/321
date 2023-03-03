insert into contract_position_incoterms(id, contract_position_id, supply_condition_id, supply_direction_id)
select md5(random()::text || clock_timestamp()::text)::uuid,p.id, p.supply_condition_id, p.supply_direction_id
    from contract_positions p
    where p.supply_condition_id is not null and p.supply_direction_id is not null;
