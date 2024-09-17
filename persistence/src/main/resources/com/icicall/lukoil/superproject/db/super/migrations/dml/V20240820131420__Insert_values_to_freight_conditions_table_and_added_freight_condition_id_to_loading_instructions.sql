with unique_freights_names as (select distinct freight_conditions
                               from loading_instructions
                               where freight_conditions is not null)
insert into freight_conditions(id, name, active)
    select (md5(random()::text || clock_timestamp()::text)::uuid), freight_conditions, true
    from unique_freights_names
on conflict do nothing;

update loading_instructions as l
set freight_condition_id = (select id
                            from freight_conditions f
                            where f.name = l.freight_conditions)
where l.freight_conditions is not null;

update loading_instructions_aud as l
set freight_condition_id = (select id
                            from freight_conditions f
                            where f.name = l.freight_conditions)
where l.freight_conditions is not null;
