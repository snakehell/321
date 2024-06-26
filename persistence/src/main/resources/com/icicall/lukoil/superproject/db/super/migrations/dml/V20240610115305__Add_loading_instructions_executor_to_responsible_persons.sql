DO
$$
    DECLARE
        rp_id uuid;
    BEGIN
        rp_id = (select id from responsible_persons where login = 'patokaoo');

        if (rp_id is null)
        then
            rp_id = md5(random()::text || clock_timestamp()::text)::uuid;

            insert into responsible_persons (id, login, last_name, english_last_name, name, english_name, middle_name, english_post, phone, company_id, email)
            select rp_id, 'patokaoo', 'Патока', 'Patoka', 'Олег', 'Oleg', 'Олегович',
                   'Crude oil sales department', '7-499-973-70-58', counterparties.id, 'patokaoo@lukoil.com'
            from counterparties
            where code = '1071';
        end if;

        insert into authorities (id, printed_form_authority, by_default, responsible_person_id)
        select md5(random()::text || clock_timestamp()::text)::uuid, 'LOADING_INSTRUCTION_SIGNATORY', false, rp_id
        where not exists (select 1
                          from authorities a
                          where a.printed_form_authority = 'LOADING_INSTRUCTION_SIGNATORY'
                          and a.responsible_person_id = rp_id);

        update loading_instructions
        set executive_id = rp_id;
    END;
$$;
