alter table if exists loading_instructions
    add column if not exists executive_id uuid;

alter table loading_instructions
    add constraint loading_instructions_executive_id_fk foreign key (executive_id) references responsible_persons (id);

alter table if exists loading_instructions_aud
    add column if not exists executive_id uuid;
