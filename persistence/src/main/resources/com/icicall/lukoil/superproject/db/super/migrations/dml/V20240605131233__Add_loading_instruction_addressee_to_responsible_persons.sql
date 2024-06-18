with vals as (
    insert into responsible_persons (id, last_name, english_last_name, name, english_name, middle_name, company_id, email, refer_name)
        select md5(random()::text || clock_timestamp()::text)::uuid, 'Зашихин', 'ZASHIHIN', 'Алексей', 'Alexey', 'Владимирович',
               counterparties.id, 'ZashihinAV@lch.lukoil.com', 'Mr'
        from counterparties
        where code = '1037'
        and not exists (select 1
                        from responsible_persons
                        where email = 'ZashihinAV@lch.lukoil.com')
    returning id, company_id),
auth as (
    insert into authorities (id, printed_form_authority, by_default, responsible_person_id)
        select md5(random()::text || clock_timestamp()::text)::uuid, 'LOADING_INSTRUCTION_ADDRESSEE', false, vals.id
        from vals
        where not exists (select 1
                          from authorities
                          where printed_form_authority = 'LOADING_INSTRUCTION_ADDRESSEE'
                          and responsible_person_id = vals.id))
update loading_instructions
set addressee_id = vals.id
from vals
where counterparty_id = vals.company_id;
