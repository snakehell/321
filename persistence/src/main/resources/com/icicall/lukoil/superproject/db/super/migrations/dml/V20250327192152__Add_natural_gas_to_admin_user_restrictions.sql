insert into user_restriction_elements(id, username, type, value)
select gen_random_uuid(), 'admin', 'CARGO_TYPE', 'NATURAL_GAS'
    where not exists(
        select 1 from user_restriction_elements f
        where f.username = 'admin' and f.type = 'CARGO_TYPE' and f.value = 'NATURAL_GAS');
