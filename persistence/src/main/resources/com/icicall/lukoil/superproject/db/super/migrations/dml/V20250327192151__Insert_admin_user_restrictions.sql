insert into user_restrictions(username)
select 'admin'
where not exists(select 1 from user_restrictions f where f.username = 'admin');

insert into user_restriction_elements(id, username, type, value)
select gen_random_uuid(), 'admin', 'CARGO_TYPE', 'OIL_PRODUCT'
where not exists(
    select 1 from user_restriction_elements f
    where f.username = 'admin' and f.type = 'CARGO_TYPE' and f.value = 'OIL_PRODUCT');

insert into user_restriction_elements(id, username, type, value)
select gen_random_uuid(), 'admin', 'CARGO_TYPE', 'OIL'
where not exists(
    select 1 from public.user_restriction_elements f
    where f.username = 'admin' and f.type = 'CARGO_TYPE' and f.value = 'OIL');

insert into user_restriction_elements(id, username, type, value)
select gen_random_uuid(), 'admin', 'CARGO_TYPE', 'GAS_CONDENSATE'
where not exists(
    select 1 from user_restriction_elements f
    where f.username = 'admin' and f.type = 'CARGO_TYPE' and f.value = 'GAS_CONDENSATE');
