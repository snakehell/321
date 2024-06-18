alter table if exists loading_instructions
    add column if not exists addressee_id uuid;

alter table loading_instructions
    add constraint loading_instructions_addressee_id_fk foreign key (addressee_id) references responsible_persons (id);

alter table if exists loading_instructions_aud
    add column if not exists addressee_id uuid;
