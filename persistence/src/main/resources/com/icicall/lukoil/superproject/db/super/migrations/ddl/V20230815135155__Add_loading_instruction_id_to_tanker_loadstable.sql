alter table if exists tankerloads
    add column if not exists loading_instruction_id uuid;

alter table tankerloads
    add constraint tankerloads_loading_instruction_id_fk foreign key (loading_instruction_id) references loading_instructions (id);

alter table if exists tankerloads_aud
    add column if not exists loading_instruction_id uuid;
