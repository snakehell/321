alter table if exists loading_instructions
    add column if not exists oil_type_id uuid;

alter table loading_instructions
    add constraint loading_instructions_oil_type_id_fk foreign key (oil_type_id) references oil_types (id);

alter table if exists loading_instructions_aud
    add column if not exists oil_type_id uuid;
