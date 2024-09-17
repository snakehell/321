with unique_signing_names as (select distinct signing_conditions
                              from loading_instructions
                              where signing_conditions is not null)
insert into signing_conditions(id, name, active)
select (md5(random()::text || clock_timestamp()::text)::uuid), signing_conditions, true
from unique_signing_names
on conflict do nothing;

update loading_instructions as l
set signing_condition_id = (select id
                            from signing_conditions s
                            where s.name = l.signing_conditions)
where l.signing_conditions is not null;

update loading_instructions_aud as l
set signing_condition_id = (select id
                            from signing_conditions s
                            where s.name = l.signing_conditions)
where l.signing_conditions is not null;
