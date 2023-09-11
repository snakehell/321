alter table if exists loading_instructions
    add column if not exists tankerload_id  uuid not null,
    add column if not exists customer_id    uuid not null;

alter table loading_instructions
    add constraint loading_instructions_tankerload_id_fk foreign key (tankerload_id) references tankerloads (id),
    add constraint loading_instructions_customer_id_fk foreign key (customer_id) references counterparties (id);

alter table if exists loading_instructions_aud
    add column if not exists tankerload_id  uuid,
    add column if not exists customer_id    uuid;
