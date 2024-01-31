update user_restriction_elements
set id = gen_random_uuid()
where id is null;
